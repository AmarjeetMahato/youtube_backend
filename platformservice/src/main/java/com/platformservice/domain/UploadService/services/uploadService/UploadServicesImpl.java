package com.platformservice.domain.UploadService.services.uploadService;


import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.platformservice.domain.UploadService.dtos.VideoProcessRequest;
import com.platformservice.domain.UploadService.dtos.upload.UploadDto;
import com.platformservice.domain.UploadService.dtos.upload.UploadInternalResponse;
import com.platformservice.domain.UploadService.dtos.upload.UploadResponseDto;
import com.platformservice.domain.UploadService.dtos.upload.UploadUpdateDto;
import com.platformservice.domain.UploadService.entity.Upload;
import com.platformservice.domain.UploadService.enums.UploadStatus;
import com.platformservice.domain.UploadService.mapper.UploadMapper;
import com.platformservice.domain.UploadService.repository.UploadRepository;
import com.platformservice.domain.UploadService.services.uploadChunkService.IUploadChunkService;
import com.platformservice.globalExceptions.BadRequestException;
import com.platformservice.globalExceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadServicesImpl implements IUploadService {
    private final Cloudinary cloudinary;
    private final Executor virtualThreadExecutor; // Injecting Virtual Thread Bean
    private  final UploadRepository uploadRepository;
    private  final UploadMapper uploadMapper;
    private  final IUploadChunkService uploadChunkService;
    private  final WebClient webClient;

    @Lazy
    private  final  UploadServicesImpl self;

    @Override
    @Transactional
    public UploadResponseDto createUpload(UploadDto uploadDto) {

        boolean exists = uploadRepository.existsByStoredFileName(
                        uploadDto.getStoredFileName()
                );

        if (exists) {
            throw new BadRequestException("Stored file already exists");
        }

        Upload upload = uploadMapper.toEntity(uploadDto);

        upload.setUploadStatus( UploadStatus.PENDING);

        Upload savedUpload =  uploadRepository.save(upload);


        UploadResponseDto response = uploadMapper.toResponse(savedUpload);

        response.setMessage("Upload initialized successfully");

        return response;
    }

    @Override
    @Transactional
    public UploadResponseDto uploadChunk(String uploadId, Integer chunkIndex, Integer totalChunks, MultipartFile file) {
        Upload upload = uploadRepository.findById(uploadId)
                .orElseThrow(() -> new ResourceNotFoundException("Upload not found"));

        if (upload.getUploadStatus() == UploadStatus.COMPLETED) {
            throw new BadRequestException("Upload already completed");
        }

        // Save physical chunk and DB record via your existing service
        uploadChunkService.saveChunk(uploadId, chunkIndex, totalChunks, file);

        upload.setUploadStatus(UploadStatus.UPLOADING);
        uploadRepository.save(upload);

        UploadResponseDto response = uploadMapper.toResponse(upload);
        response.setMessage("Chunk " + chunkIndex + " uploaded successfully");
        return response;
    }

    @Override
    @Transactional
    public UploadResponseDto completeUpload(String uploadId) {

           Upload upload = uploadRepository.findById(uploadId).orElseThrow(
                   ()->  new ResourceNotFoundException("Upload not found")
           );
        // 1. Mark as PROCESSING so the UI knows we are working on it
        upload.setUploadStatus(UploadStatus.PROCESSING);
        Upload savedUpload =  uploadRepository.save(upload);

        // 2. Offload the heavy merging and cloud upload to a Virtual Thread
        CompletableFuture.runAsync(()->{

            try{
                // A. Merge the chunks
               File mergedVideo = uploadChunkService.mergeChunks(uploadId);

                // B. Upload to Cloudinary (Blocking I/O)
                 Map uploadResult = uploadFinalVideo(mergedVideo, uploadId);

                // C. Update DB (Run in a separate small transaction)
                self.updateDatabaseWithCloudinaryData(uploadId, uploadResult);

                // 4. Call Video Service (Notify for transcoding)
                webClient.post()
                        .uri("api/v1/process")
                        .bodyValue(new VideoProcessRequest(uploadId))
                        .retrieve()
                        .bodyToMono(Void.class)
                        .doOnSuccess(v -> log.info("Video service notified for upload: {}", uploadId))
                        .doOnError(e -> log.error("Failed to notify video service: {}", e.getMessage()))
                        .subscribe(); // Non-blocking fire-and-forget

                uploadChunkService.deleteAllChunks(uploadId);
                mergedVideo.delete();
            } catch (Exception e) {
                log.error("Background completion failed for upload: {}", uploadId, e);
                updateUploadStatus(uploadId, UploadStatus.FAILED);
            }
        }, virtualThreadExecutor);

        UploadResponseDto response =    uploadMapper.toResponse(savedUpload);
        response.setMessage("Video processing started in the background");
        return  response;

    }

    @Override
    public UploadResponseDto fetchUploadById(String uploadId) {

        Upload upload = uploadRepository.findById(uploadId).orElseThrow(() ->
                                new ResourceNotFoundException("Upload not found"));

        UploadResponseDto response = uploadMapper.toResponse(upload);
        response.setUploadedChunks(uploadChunkService.getUploadedChunks(uploadId));
        return response;
    }

    @Override
    public List<UploadResponseDto> fetchUploadsByUserId(String userId) {

        if (userId == null || userId.isBlank()) {
            throw new BadRequestException("User ID is required");
        }

        List<Upload> uploads = uploadRepository.findByUserId(userId);

        if (uploads.isEmpty()) {
            return List.of();
        }

        // =====================================================
        // 3. MAP + ADD CHUNK PROGRESS
        // =====================================================

        return uploads.stream().map(upload -> {

                    UploadResponseDto response = uploadMapper.toResponse(upload);

                    List<Integer> chunks = uploadChunkService.getUploadedChunks(upload.getId());

                    response.setUploadedChunks(chunks);

                    response.setUploadedChunkCount(chunks.size());

                    return response;
                })
                .toList();
    }

    @Override
    public List<UploadResponseDto> fetchAllUploads() {

        List<Upload> uploads = uploadRepository.findAll();

        if (uploads.isEmpty()) {
            return List.of();
        }

        return uploads.stream().map(upload -> {

                    UploadResponseDto response = uploadMapper.toResponse(upload);

                    response.setUploadedChunks(uploadChunkService.getUploadedChunks(upload.getId()));

                    response.setUploadedChunkCount(
                            response.getUploadedChunks().size()
                    );

                    return response;
                })
                .toList();
    }

    @Override
    @Transactional
    public void deleteUpload(String uploadId) {

        Upload upload =
                uploadRepository.findById(uploadId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Upload not found"
                                ));

        // 1. Delete all chunks first
        uploadChunkService.deleteAllChunks(uploadId);

        // 2. Delete upload record
        uploadRepository.delete(upload);
    }

    @Override
    @Transactional
    public void cancelUpload(String uploadId) {

        Upload upload =
                uploadRepository.findById(uploadId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Upload not found"
                                ));

        if (upload.getUploadStatus() == UploadStatus.COMPLETED) {
            throw new BadRequestException(
                    "Cannot cancel completed upload"
            );
        }

        upload.setUploadStatus(UploadStatus.CANCELLED);

        upload.setFailureReason("Cancelled by user");

        uploadRepository.save(upload);

        // Optional cleanup
        uploadChunkService.deleteAllChunks(uploadId);
    }

    @Override
    public UploadResponseDto getUploadStatus(String uploadId) {

        Upload upload =
                uploadRepository.findById(uploadId).orElseThrow(() ->
                                new ResourceNotFoundException("Upload not found"));

        UploadResponseDto response = uploadMapper.toResponse(upload);

        List<Integer> chunks = uploadChunkService.getUploadedChunks(uploadId);

        response.setUploadedChunks(chunks);

        response.setUploadedChunkCount(chunks.size());

        response.setMessage("Upload status fetched successfully");

        return response;
    }


    @Override
    @Transactional
    public UploadResponseDto updateUpload(String uploadId, UploadUpdateDto updateDto) {


        Upload upload = uploadRepository.findById(uploadId).orElseThrow(() ->
                                new ResourceNotFoundException("Upload not found"));

        // =====================================================
        // 2. VALIDATION (DON'T ALLOW UPDATE AFTER COMPLETION)
        // =====================================================

        if (upload.getUploadStatus() == UploadStatus.COMPLETED) {
            throw new BadRequestException("Cannot update completed upload");
        }

        // =====================================================
        // 3. UPDATE ONLY METADATA
        // =====================================================

           uploadMapper.updateEntity(upload,updateDto);

        Upload savedUpload = uploadRepository.save(upload);


        UploadResponseDto response = uploadMapper.toResponse(savedUpload);

        response.setUploadedChunks(uploadChunkService.getUploadedChunks(uploadId));

        response.setUploadedChunkCount(response.getUploadedChunks().size());

        response.setMessage("Upload updated successfully");

        return response;
    }

    @Override
    @Transactional
    public UploadResponseDto retryUpload(String uploadId) {

        // =====================================================
        // 1. FETCH UPLOAD
        // =====================================================

        Upload upload = uploadRepository.findById(uploadId).orElseThrow(() ->
                                new ResourceNotFoundException("Upload not found"));

        // =====================================================
        // 2. VALIDATION
        // =====================================================

        if (upload.getUploadStatus() == UploadStatus.COMPLETED) {
            throw new BadRequestException("Cannot retry completed upload");
        }

        // =====================================================
        // 3. RESET UPLOAD STATE
        // =====================================================

        upload.setUploadStatus(UploadStatus.PENDING);

        upload.setFailureReason(null);

        upload.setProcessingStartedAt(null);

        upload.setProcessingCompletedAt(null);

        upload.setIsProcessed(false);

        // =====================================================
        // 4. CLEAN OLD FAILED CHUNKS
        // =====================================================

        uploadChunkService.deleteAllChunks(uploadId);

        // =====================================================
        // 5. SAVE
        // =====================================================

        Upload savedUpload = uploadRepository.save(upload);

        // =====================================================
        // 6. RESPONSE
        // =====================================================

        UploadResponseDto response = uploadMapper.toResponse(savedUpload);

        response.setUploadedChunks(List.of());

        response.setUploadedChunkCount(0);

        response.setMessage("Upload retry initialized successfully");

        return response;
    }

    @Override
    public UploadInternalResponse getUploadById(String uploadId) {
           Upload upload =  uploadRepository.findById(uploadId).orElseThrow(
                   ()-> new ResourceNotFoundException("Upload not found")
           );

        return UploadInternalResponse.builder()
                .uploadId(uploadId)
                .cloudinaryUrl(upload.getCloudinaryUrl())
                .contentType(upload.getContentType())
                .build();
    }

    /**
     * Updates the database with final Cloudinary metadata.
     * Uses REQUIRES_NEW to ensure a fresh transaction for the background virtual thread.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateDatabaseWithCloudinaryData(String uploadId, Map uploadResult) {
        Upload upload = uploadRepository.findById(uploadId)
                .orElseThrow(() -> new ResourceNotFoundException("Upload record not found during async update"));

        String secureUrl = uploadResult.get("secure_url").toString();
        String publicId = uploadResult.get("public_id").toString();

        upload.setCloudinaryUrl(secureUrl);
        upload.setCloudinaryPublicId(publicId);
        upload.setUploadStatus(UploadStatus.COMPLETED);

        uploadRepository.save(upload);
        log.info("Successfully finalized upload {} with Cloudinary URL: {}", uploadId, secureUrl);
    }

    /**
     * Specifically updates only the status, used for marking failures in the background.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateUploadStatus(String uploadId, UploadStatus status) {
        uploadRepository.findById(uploadId).ifPresent(upload -> {
            upload.setUploadStatus(status);
            uploadRepository.save(upload);
            log.warn("Upload {} status updated to {}", uploadId, status);
        });
    }

    private Map uploadFinalVideo(File finalVideoFile, String uploadId) {

        try {
            return cloudinary.uploader().upload(
                    finalVideoFile,
                    ObjectUtils.asMap(

                            "resource_type", "video",
                            "folder",
                            "videos/original",
                            "public_id",
                            uploadId,
                            "overwrite",
                            true
                    )
            );

        } catch (Exception exception) {

            throw new RuntimeException(
                    "Failed to upload video to Cloudinary",
                    exception
            );
        }
    }

}

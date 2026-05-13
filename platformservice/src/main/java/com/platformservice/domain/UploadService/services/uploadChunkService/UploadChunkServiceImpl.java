package com.platformservice.domain.UploadService.services.uploadChunkService;

import com.platformservice.domain.UploadService.entity.UploadChunk;
import com.platformservice.domain.UploadService.repository.UploadChunkRepository;
import com.platformservice.globalExceptions.BadRequestException;
import com.platformservice.globalExceptions.InternalServerError;
import com.platformservice.globalExceptions.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UploadChunkServiceImpl implements  IUploadChunkService {

    private  final UploadChunkRepository uploadChunkRepository;

    @Override
    @Transactional
    public void saveChunk(String uploadId, Integer chunkIndex, Integer totalChunks, MultipartFile file) {

        // 1. Validate chunk
        validateChunk(chunkIndex, totalChunks, file);

        // 2. Prevent duplicate upload
        boolean exists = isChunkUploaded(uploadId, chunkIndex);

        if (exists) {
            return;
        }

        // 3. Store physical chunk
        String chunkPath = storeChunkFile(uploadId, chunkIndex, file);

        // 4. Save DB metadata
        UploadChunk uploadChunk = UploadChunk.builder()
                .uploadId(uploadId)
                .chunkIndex(chunkIndex)
                .totalChunks(totalChunks)
                .chunkPath(chunkPath)
                .uploaded(true)
                .chunkSize(file.getSize())
                .build();

        uploadChunkRepository.save(uploadChunk);
    }

    @Override
    public boolean isChunkUploaded(String uploadId, Integer chunkIndex) {
        return uploadChunkRepository.existsByUploadIdAndChunkIndex(uploadId,chunkIndex);
    }

    @Override
    public List<Integer> getUploadedChunks(String uploadId) {

        return uploadChunkRepository
                .findByUploadId(uploadId)
                .stream()
                .map(UploadChunk::getChunkIndex)
                .sorted()
                .toList();
    }


    @Override
    public File mergeChunks(String uploadId) {

        try {

            List<UploadChunk> chunks = uploadChunkRepository.findByUploadIdOrderByChunkIndexAsc(uploadId);

            if (chunks.isEmpty()) {
                throw new ResourceNotFoundException("No chunks found");
            }

            // -----------------------------------------
            // 2. CREATE OUTPUT FILE
            // -----------------------------------------

            String finalDirectory =  "uploads/final/";

            File directory = new File(finalDirectory);

            if (!directory.exists()) {
                directory.mkdirs();
            }

            File mergedFile = new File(finalDirectory + uploadId + ".mp4" );

            // -----------------------------------------
            // 3. MERGE ALL PART FILES
            // -----------------------------------------

            try (
                    FileOutputStream outputStream = new FileOutputStream(mergedFile, true)
            ) {

                for (UploadChunk chunk : chunks) {

                    File chunkFile = new File(chunk.getChunkPath());
                    Files.copy(chunkFile.toPath(), outputStream);
                }
            }

            // -----------------------------------------
            // 4. RETURN MERGED FILE
            // -----------------------------------------

            return mergedFile;

        } catch (Exception exception) {

            throw new RuntimeException(
                    "Failed to merge chunks",
                    exception
            );
        }
    }

    @Override
    public void deleteAllChunks(String uploadId) {
        List<UploadChunk> chunks = uploadChunkRepository.findByUploadId(uploadId);

        if (chunks.isEmpty()) {
            return;
        }

        for (UploadChunk chunk:chunks){
             try{
                  File file = new File(chunk.getChunkPath());
                  if(file.exists()){
                       file.delete();
                  }
             } catch (Exception e) {
                 throw new RuntimeException(e);
             }
        }
        // =====================================================
        // 3. DELETE DB RECORDS
        // =====================================================

        uploadChunkRepository.deleteAll(chunks);
    }

    private void validateChunk(Integer chunkIndex, Integer totalChunks, MultipartFile file) {

        if (chunkIndex == null || chunkIndex < 0) {
            throw new BadRequestException("Invalid chunk index");
        }

        if (totalChunks == null || totalChunks <= 0) {
            throw new BadRequestException("Invalid total chunks");
        }

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Chunk file is empty");
        }
    }

    private String storeChunkFile(String uploadId, Integer chunkIndex, MultipartFile file) {

        try {
            // ✅ Root upload directory
            String rootPath = "uploads";

            // ✅ Upload-specific directory
            String uploadDirectoryPath =  rootPath + File.separator + uploadId;

            File uploadDirectory = new File(uploadDirectoryPath);

            // ✅ Create directory if not exists
            if (!uploadDirectory.exists()) {

                boolean created = uploadDirectory.mkdirs();
                if (!created) {
                    throw new InternalServerError("Failed to create upload directory");
                }
            }

            // ✅ Chunk filename
            String chunkFileName =  chunkIndex + ".part";

            // ✅ Final chunk path
            String chunkPath = uploadDirectoryPath + File.separator + chunkFileName;

            File destinationFile = new File(chunkPath);

            // ✅ Store chunk physically
            file.transferTo(destinationFile);

            // ✅ Return stored chunk path
            return chunkPath;

        } catch (IOException exception) {
            throw new RuntimeException("Failed to store chunk file", exception);
        }
    }
}

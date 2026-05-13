package com.youtube.domain.Videos.services;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.youtube.domain.Videos.dto.UploadInternalResponse;
import com.youtube.domain.Videos.dto.VideoDto;
import com.youtube.domain.Videos.dto.VideoProcessRequestDto;
import com.youtube.domain.Videos.entity.Video;
import com.youtube.domain.Videos.mapper.VideoMapper;
import com.youtube.domain.Videos.repository.VideoRepository;
import com.youtube.globalException.BadRequestException;
import com.youtube.globalException.InternalServerError;
import com.youtube.globalException.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoServiceImpl implements IVideoService {

    @Qualifier("videoExecutor")
    private final Executor videoExecutor;
    private  final Cloudinary cloudinary;
    private  final WebClient webClient;
    private  final   VideoRepository videoRepository;
    private  final   VideoMapper videoMapper;
      final    VideoProcessingService videoProcessingService;

    @Override
    public void createVideo(String uploadId) {

        // 1. Fetch upload metadata from Upload Service
        UploadInternalResponse uploadData =
                webClient.get()
                        .uri("http://upload-service/internal/uploads/{id}", uploadId)
                        .retrieve()
                        .bodyToMono(UploadInternalResponse.class)
                        .block();

        // 2. Validate response
        if (uploadData == null) {
            throw new InternalServerError("Failed to fetch upload metadata from Upload Service");
        }

        // 3. Get Cloudinary RAW video URL
        String rawVideoUrl = uploadData.getCloudinaryUrl();

        if (rawVideoUrl == null || rawVideoUrl.isBlank()) {
            throw new ResourceNotFoundException("Cloudinary URL not found for upload: " + uploadId);
        }

        try {
            // 4. Create temp file
            Path tempPath = Files.createTempFile("raw-video-", ".mp4");

            // 5. Download RAW video from Cloudinary
            try (InputStream inputStream =
                         new URL(rawVideoUrl).openStream()) {

                Files.copy(
                        inputStream,
                        tempPath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            // 6. Start async FFmpeg processing
            CompletableFuture.runAsync(() -> {

                try {

                    videoProcessingService.processAndUpload(uploadId, tempPath);

                } catch (Exception e) {

                    log.error(
                            "Video processing failed for uploadId: {}",
                            uploadId,
                            e
                    );
                }

            }, videoExecutor);

        } catch (Exception exception) {

            throw new RuntimeException(
                    "Failed to download and process video",
                    exception
            );
        }
    }

    @Override
    public Video fetchVideo(String videoId) {
           if(videoId == null || videoId.isEmpty()) throw new BadRequestException("videoId is required");
           return  videoRepository.findById(videoId)
                   .orElseThrow(()-> new ResourceNotFoundException("Video not found with Id " + videoId));
    }

    @Override
    public List<Video> fetchAllVideos(int limit, int page) {
        // 1. Pageable ऑब्जेक्ट बनाएँ (पेज नंबर, साइज, और सॉर्टिंग)
        // यहाँ हम 'createdAt' के आधार पर लेटेस्ट वीडियो सबसे ऊपर दिखा रहे हैं
        Pageable pageable = PageRequest.of(page, limit, Sort.by("createdAt").descending());

        // 2. Repository से पेज फेच करें
        Page<Video> videoPage = videoRepository.findAll(pageable);

        // 3. कंटेंट को लिस्ट के रूप में वापस करें
        return videoPage.getContent();
    }

    @Override
    @Transactional
    public void deleteVideo(String videoId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));
        try {
            // 2. Cloudinary से फाइल्स डिलीट करें (Optional but recommended)
            // आप 'videoId' नाम का पूरा फोल्डर क्लाउड से डिलीट कर सकते हैं
            deleteFolderFromCloudinary(videoId);

            // 3. डेटाबेस से डिलीट करें
            // अगर आपने CascadeType.ALL लगाया है, तो Quality और Index अपने आप डिलीट हो जाएंगे
            videoRepository.delete(video);

            System.out.println("✅ Video and all related data deleted successfully: " + videoId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete video: " + e.getMessage());
        }
    }

    private void deleteFolderFromCloudinary(String videoId) throws Exception {
        // क्लाउड पर फोल्डर का पाथ (जैसे 'videos/video123')
        String folderPath = "videos/" + videoId;

        // 1. फोल्डर के अंदर की सभी फाइल्स डिलीट करें
        cloudinary.api().deleteResourcesByPrefix(folderPath, ObjectUtils.emptyMap());

        // 2. खाली फोल्डर को डिलीट करें
        cloudinary.api().deleteFolder(folderPath, ObjectUtils.emptyMap());
    }
}

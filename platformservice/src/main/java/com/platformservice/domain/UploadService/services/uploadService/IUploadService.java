package com.platformservice.domain.UploadService.services.uploadService;


import com.platformservice.domain.UploadService.dtos.upload.UploadDto;
import com.platformservice.domain.UploadService.dtos.upload.UploadInternalResponse;
import com.platformservice.domain.UploadService.dtos.upload.UploadResponseDto;
import com.platformservice.domain.UploadService.dtos.upload.UploadUpdateDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IUploadService {

    UploadResponseDto createUpload(UploadDto uploadDto);

    UploadResponseDto uploadChunk(
            String uploadId,
            Integer chunkIndex,
            Integer totalChunks,
            MultipartFile file
    );

    UploadResponseDto completeUpload(String uploadId);
    UploadResponseDto fetchUploadById(String uploadId);

    List<UploadResponseDto> fetchUploadsByUserId(String userId);

    List<UploadResponseDto> fetchAllUploads();

    UploadResponseDto updateUpload(
            String uploadId,
            UploadUpdateDto updateDto
    );

    void deleteUpload(String uploadId);
    void cancelUpload(String uploadId);

    UploadResponseDto getUploadStatus(String uploadId);

    UploadResponseDto retryUpload(String uploadId);

    UploadInternalResponse getUploadById(String uploadId);
}
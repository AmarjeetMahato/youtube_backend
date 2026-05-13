package com.platformservice.domain.UploadService.mapper;


import com.platformservice.domain.UploadService.dtos.upload.UploadDto;
import com.platformservice.domain.UploadService.dtos.upload.UploadResponseDto;
import com.platformservice.domain.UploadService.dtos.upload.UploadUpdateDto;
import com.platformservice.domain.UploadService.entity.Upload;
import com.platformservice.domain.UploadService.enums.UploadStatus;
import com.platformservice.globalExceptions.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class UploadMapper {

    // =========================================================
    // DTO → ENTITY
    // =========================================================

    public Upload toEntity(UploadDto dto) {

        if (dto == null) {
            throw new BadRequestException(
                    "UploadDto must not be null"
            );
        }

        return Upload.builder()
                .userId(dto.getUserId())
                .videoId(dto.getVideoId())
                .originalFileName(dto.getOriginalFileName())
                .storedFileName(dto.getStoredFileName())
                .filePath(dto.getFilePath())
                .fileSize(dto.getFileSize())
                .contentType(dto.getContentType())
                .fileExtension(dto.getFileExtension())
                .uploadStatus(
                        dto.getUploadStatus() != null
                                ? dto.getUploadStatus()
                                : UploadStatus.PENDING
                )
                .build();
    }

    // =========================================================
    // UPDATE ENTITY
    // =========================================================

    public void updateEntity(Upload upload, UploadUpdateDto dto) {

        if (upload == null) {
            throw new BadRequestException(
                    "Upload entity must not be null"
            );
        }

        if (dto == null) {
            throw new BadRequestException(
                    "UploadUpdateDto must not be null"
            );
        }

        // =====================================================
        // FILE INFO
        // =====================================================

        if (dto.getOriginalFileName() != null) {
            upload.setOriginalFileName(
                    dto.getOriginalFileName()
            );
        }

        if (dto.getStoredFileName() != null) {
            upload.setStoredFileName(
                    dto.getStoredFileName()
            );
        }

        if (dto.getFilePath() != null) {
            upload.setFilePath(dto.getFilePath());
        }

        // =====================================================
        // FILE METADATA
        // =====================================================

        if (dto.getFileSize() != null) {
            upload.setFileSize(dto.getFileSize());
        }

        if (dto.getContentType() != null) {
            upload.setContentType(
                    dto.getContentType()
            );
        }

        if (dto.getFileExtension() != null) {
            upload.setFileExtension(
                    dto.getFileExtension()
            );
        }

        // =====================================================
        // STATUS
        // =====================================================

        if (dto.getUploadStatus() != null) {
            upload.setUploadStatus(
                    dto.getUploadStatus()
            );
        }

        // =====================================================
        // SECURITY FLAGS
        // =====================================================

        if (dto.getIsDeleted() != null) {
            upload.setIsDeleted(
                    dto.getIsDeleted()
            );
        }

        if (dto.getIsProcessed() != null) {
            upload.setIsProcessed(
                    dto.getIsProcessed()
            );
        }

        if (dto.getIsPublic() != null) {
            upload.setIsPublic(
                    dto.getIsPublic()
            );
        }

        // =====================================================
        // PROCESSING
        // =====================================================

        if (dto.getFailureReason() != null) {
            upload.setFailureReason(
                    dto.getFailureReason()
            );
        }

        if (dto.getProcessingStartedAt() != null) {
            upload.setProcessingStartedAt(
                    dto.getProcessingStartedAt()
            );
        }

        if (dto.getProcessingCompletedAt() != null) {
            upload.setProcessingCompletedAt(
                    dto.getProcessingCompletedAt()
            );
        }
    }

    // =========================================================
    // ENTITY → RESPONSE DTO
    // =========================================================

    public UploadResponseDto toResponse(Upload upload) {

        if (upload == null) {
            throw new BadRequestException(
                    "Upload entity must not be null"
            );
        }

        return UploadResponseDto.builder()
                .id(upload.getId())
                .userId(upload.getUserId())
                .videoId(upload.getVideoId())
                .originalFileName(
                        upload.getOriginalFileName()
                )
                .storedFileName(
                        upload.getStoredFileName()
                )
                .filePath(upload.getFilePath())
                .fileSize(upload.getFileSize())
                .contentType(upload.getContentType())
                .fileExtension(
                        upload.getFileExtension()
                )
                .uploadStatus(
                        upload.getUploadStatus()
                )
                .isDeleted(upload.getIsDeleted())
                .isProcessed(upload.getIsProcessed())
                .isPublic(upload.getIsPublic())
                .processingStartedAt(
                        upload.getProcessingStartedAt()
                )
                .processingCompletedAt(
                        upload.getProcessingCompletedAt()
                )
                .failureReason(
                        upload.getFailureReason()
                )
                .createdAt(upload.getCreatedAt())
                .updatedAt(upload.getUpdatedAt())
                .message("Upload fetched successfully")
                .build();
    }
}
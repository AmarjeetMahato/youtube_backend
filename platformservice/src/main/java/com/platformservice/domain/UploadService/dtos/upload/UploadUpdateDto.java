package com.platformservice.domain.UploadService.dtos.upload;


import com.platformservice.domain.UploadService.enums.UploadStatus;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UploadUpdateDto {

    // =========================================================
    // FILE INFO
    // =========================================================

    @Size(
            max = 255,
            message = "Original file name must not exceed 255 characters"
    )
    private String originalFileName;

    @Size(
            max = 255,
            message = "Stored file name must not exceed 255 characters"
    )
    private String storedFileName;

    @Size(
            max = 1000,
            message = "File path must not exceed 1000 characters"
    )
    private String filePath;

    // =========================================================
    // FILE METADATA
    // =========================================================

    @Positive(message = "File size must be greater than 0")
    private Long fileSize;

    @Size(
            max = 100,
            message = "Content type must not exceed 100 characters"
    )
    private String contentType;

    @Size(
            max = 20,
            message = "File extension must not exceed 20 characters"
    )
    private String fileExtension;

    // =========================================================
    // STATUS
    // =========================================================

    private UploadStatus uploadStatus;

    // =========================================================
    // SECURITY FLAGS
    // =========================================================

    private Boolean isDeleted;

    private Boolean isProcessed;

    private Boolean isPublic;

    // =========================================================
    // PROCESSING
    // =========================================================

    @Size(
            max = 2000,
            message = "Failure reason must not exceed 2000 characters"
    )
    private String failureReason;

    private LocalDateTime processingStartedAt;

    private LocalDateTime processingCompletedAt;
}
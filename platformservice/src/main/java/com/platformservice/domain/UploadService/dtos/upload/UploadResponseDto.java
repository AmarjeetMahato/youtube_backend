package com.platformservice.domain.UploadService.dtos.upload;


import com.platformservice.domain.UploadService.enums.UploadStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UploadResponseDto {

    private List<Integer> uploadedChunks;

    private Integer totalChunks;

    private Integer uploadedChunkCount;

    // =========================================================
    // PRIMARY INFO
    // =========================================================

    private String id;

    private String userId;

    private String videoId;

    // =========================================================
    // FILE INFO
    // =========================================================

    private String originalFileName;

    private String storedFileName;

    private String filePath;

    // =========================================================
    // FILE METADATA
    // =========================================================

    private Long fileSize;

    private String contentType;

    private String fileExtension;

    // =========================================================
    // STATUS
    // =========================================================

    private UploadStatus uploadStatus;

    // =========================================================
    // SECURITY
    // =========================================================

    private Boolean isDeleted;

    private Boolean isProcessed;

    private Boolean isPublic;

    // =========================================================
    // PROCESSING
    // =========================================================

    private LocalDateTime processingStartedAt;

    private LocalDateTime processingCompletedAt;

    private String failureReason;

    // =========================================================
    // AUDIT
    // =========================================================

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // =========================================================
    // RESPONSE MESSAGE
    // =========================================================

    private String message;
}

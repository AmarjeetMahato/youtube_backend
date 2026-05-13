package com.platformservice.domain.UploadService.entity;


import com.platformservice.domain.UploadService.enums.UploadStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;


@Entity
@Table(
        name = "uploads",
        indexes = {
                // 🔥 Fast lookup by uploader
                @Index(name = "idx_upload_user_id", columnList = "user_id"),
                // 🔥 Fast lookup by upload status
                @Index(name = "idx_upload_status", columnList = "upload_status"),
                // 🔥 Fast lookup by video id
                @Index(name = "idx_upload_video_id", columnList = "video_id")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Upload {

    @Id
    @Column(name = "id", nullable = false, unique = true, updatable = false)
    private String id;

    // =========================================================
    // USER INFO
    // =========================================================

    @NotBlank(message = "User ID is required")
    @Column(name = "user_id", nullable = false)
    private String userId;

    // =========================================================
    // VIDEO REFERENCE
    // =========================================================

    @Column(name = "video_id")
    private String videoId;

    // =========================================================
    // FILE INFORMATION
    // =========================================================

    @NotBlank(message = "Original file name is required")
    @Size(max = 255, message = "File name must not exceed 255 characters")
    @Column(name = "original_file_name", nullable = false)
    private String originalFileName;

    @NotBlank(message = "Stored file name is required")
    @Size(max = 255, message = "Stored file name must not exceed 255 characters")
    @Column(name = "stored_file_name", nullable = false, unique = true)
    private String storedFileName;

    @NotBlank(message = "File path is required")
    @Size(max = 1000, message = "File path must not exceed 1000 characters")
    @Column(name = "file_path", nullable = false, length = 1000)
    private String filePath;

    // =========================================================
    // FILE METADATA
    // =========================================================

    @NotNull(message = "File size is required")
    @Positive(message = "File size must be greater than 0")
    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @NotBlank(message = "Content type is required")
    @Column(name = "content_type", nullable = false)
    private String contentType;

    @NotBlank(message = "File extension is required")
    @Column(name = "file_extension", nullable = false)
    private String fileExtension;

    // =========================================================
    // UPLOAD STATUS
    // =========================================================

    @Enumerated(EnumType.STRING)
    @Column(name = "upload_status", nullable = false)
    private UploadStatus uploadStatus;

    // =========================================================
    // SECURITY
    // =========================================================

    @Builder.Default
    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @Builder.Default
    @Column(name = "is_processed", nullable = false)
    private Boolean isProcessed = false;

    @Builder.Default
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = false;

    // =========================================================
    // CLOUD STORAGE INFO
    // =========================================================

    @Column(name = "cloudinary_url", length = 2000)
    private String cloudinaryUrl;

    @Column(name = "cloudinary_public_id", length = 1000)
    private String cloudinaryPublicId;

    // =========================================================
    // PROCESSING INFO
    // =========================================================

    @Column(name = "processing_started_at")
    private LocalDateTime processingStartedAt;

    @Column(name = "processing_completed_at")
    private LocalDateTime processingCompletedAt;

    @Column(name = "failure_reason", length = 2000)
    private String failureReason;

    // =========================================================
    // AUDIT
    // =========================================================

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // =========================================================
    // PRE PERSIST
    // =========================================================

    @PrePersist
    public void prePersist() {

        // 🔥 Generate UUID automatically
        if (id == null || id.isEmpty()) {
            id = UUID.randomUUID().toString();
        }

        // 🔥 Default upload status
        if (uploadStatus == null) {
            uploadStatus = UploadStatus.PENDING;
        }

        // 🔥 Default flags
        if (isDeleted == null) {
            isDeleted = false;
        }

        if (isProcessed == null) {
            isProcessed = false;
        }

        if (isPublic == null) {
            isPublic = false;
        }
    }
}
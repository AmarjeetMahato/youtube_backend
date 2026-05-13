package com.platformservice.domain.UploadService.dtos.upload;


import com.platformservice.domain.UploadService.enums.UploadStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UploadDto {

    // =========================================================
    // USER INFO
    // =========================================================

    @NotBlank(message = "User ID is required")
    private String userId;

    // =========================================================
    // VIDEO INFO
    // =========================================================

    @Size(max = 255, message = "Video ID must not exceed 255 characters")
    private String videoId;

    // =========================================================
    // FILE INFO
    // =========================================================

    @NotBlank(message = "Original file name is required")
    @Size(
            max = 255,
            message = "Original file name must not exceed 255 characters"
    )
    private String originalFileName;

    @NotBlank(message = "Stored file name is required")
    @Size(
            max = 255,
            message = "Stored file name must not exceed 255 characters"
    )
    private String storedFileName;

    @NotBlank(message = "File path is required")
    @Size(max = 1000, message = "File path must not exceed 1000 characters")
    private String filePath;

    // =========================================================
    // FILE METADATA
    // =========================================================

    @NotNull(message = "File size is required")
    @Positive(message = "File size must be greater than 0")
    private Long fileSize;

    @NotBlank(message = "Content type is required")
    @Size(
            max = 100,
            message = "Content type must not exceed 100 characters"
    )
    private String contentType;

    @NotBlank(message = "File extension is required")
    @Size(
            max = 20,
            message = "File extension must not exceed 20 characters"
    )
    private String fileExtension;

    // =========================================================
    // STATUS
    // =========================================================

    private UploadStatus uploadStatus;
}
package com.platformservice.domain.UploadService.dtos;

import jakarta.validation.constraints.NotNull;

public record VideoProcessRequest(
        @NotNull String uploadId)
{}
package com.youtube.domain.Videos.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UploadInternalResponse {

    private String uploadId;

    private String cloudinaryUrl;

    private String contentType;
}

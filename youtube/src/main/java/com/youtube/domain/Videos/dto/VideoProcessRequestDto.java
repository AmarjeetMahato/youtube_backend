package com.youtube.domain.Videos.dto;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VideoProcessRequestDto {

    @NotNull(message = "UploadId should not be Null")
    private String uploadId;


}

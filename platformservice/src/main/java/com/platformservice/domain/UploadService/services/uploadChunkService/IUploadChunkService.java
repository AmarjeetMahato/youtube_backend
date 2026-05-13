package com.platformservice.domain.UploadService.services.uploadChunkService;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

public interface IUploadChunkService {

    void saveChunk(
            String uploadId,
            Integer chunkIndex,
            Integer totalChunks,
            MultipartFile file
    );

    boolean isChunkUploaded(String uploadId, Integer chunkIndex);

    List<Integer> getUploadedChunks(String uploadId);

    File mergeChunks(String uploadId);

    void deleteAllChunks(String uploadId);
}
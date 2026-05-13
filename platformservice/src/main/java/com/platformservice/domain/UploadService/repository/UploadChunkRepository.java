package com.platformservice.domain.UploadService.repository;

import com.platformservice.domain.UploadService.entity.UploadChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

@Repository
public interface UploadChunkRepository extends JpaRepository<UploadChunk, String> {

    List<UploadChunk> findByUploadId(
            String uploadId
    );

    List<UploadChunk> findByUploadIdOrderByChunkIndexAsc(
            String uploadId
    );

    boolean existsByUploadIdAndChunkIndex(
            String uploadId,
            Integer chunkIndex
    );
}

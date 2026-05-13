package com.platformservice.domain.UploadService.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "upload_chunks",
        indexes = {

                @Index(name = "idx_upload_chunk_upload_id", columnList = "upload_id"),
                @Index(name = "idx_upload_chunk_index", columnList = "chunk_index")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UploadChunk {

    @Id
    @Column(nullable = false, updatable = false, unique = true)
    private String id;

    @Column(name = "upload_id", nullable = false)
    private String uploadId;

    @Column(name = "chunk_index", nullable = false)
    private Integer chunkIndex;

    @Column(name = "total_chunks", nullable = false)
    private Integer totalChunks;

    @Column(name = "chunk_path", nullable = false)
    private String chunkPath;

    @Column(name = "uploaded", nullable = false)
    private Boolean uploaded;

    @Column(name = "chunk_size")
    private Long chunkSize;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {

        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }

        if (uploaded == null) {
            uploaded = true;
        }
    }
}
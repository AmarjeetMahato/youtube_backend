package com.platformservice.domain.UploadService.repository;

import com.platformservice.domain.UploadService.entity.Upload;
import com.platformservice.domain.UploadService.enums.UploadStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UploadRepository extends JpaRepository<Upload, String> {

    boolean existsByStoredFileName(String storedFileName);

    List<Upload> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    Page<Upload> findAllByUserId(Long userId, Pageable pageable);

    List<Upload> findAllByUploadStatus(UploadStatus status);

    long countByUserId(Long userId);

    long countByUserIdAndUploadStatus(Long userId, UploadStatus status);

    @Query("SELECT SUM(u.fileSize) FROM Upload u WHERE u.userId = :userId")
    Long sumFileSizeByUserId(@Param("userId") Long userId);

    List<Upload> findByUserId(String userId);
}

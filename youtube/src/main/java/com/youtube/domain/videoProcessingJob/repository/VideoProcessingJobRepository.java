package com.youtube.domain.videoProcessingJob.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VideoProcessingJobRepository extends JpaRepository<VideoProcessingJobRepository,String> {
}

package com.youtube.domain.videoProcessingJob.service;

import com.youtube.domain.videoProcessingJob.repository.VideoProcessingJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VideoProcessingJobServiceImpl {

    private  final VideoProcessingJobRepository videoProcessingJobRepository;
}

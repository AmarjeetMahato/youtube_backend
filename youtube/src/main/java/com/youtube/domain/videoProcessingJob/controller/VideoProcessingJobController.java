package com.youtube.domain.videoProcessingJob.controller;

import com.youtube.domain.videoProcessingJob.service.IVideoProcessingJob;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class VideoProcessingJobController {

     private final IVideoProcessingJob videoProcessingJob;



}

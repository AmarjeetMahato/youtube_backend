package com.platformservice.domain.UploadService.controllers;


import com.platformservice.domain.UploadService.dtos.upload.UploadInternalResponse;
import com.platformservice.domain.UploadService.services.uploadService.IUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/upload")
@RequiredArgsConstructor
public class UploadController {

    private  final IUploadService uploadService;

    @GetMapping("/{uploadId}")
    public ResponseEntity<UploadInternalResponse> getUpload(@PathVariable String uploadId){

         UploadInternalResponse response = uploadService.getUploadById(uploadId);
         return  ResponseEntity.ok(response);
    }


}

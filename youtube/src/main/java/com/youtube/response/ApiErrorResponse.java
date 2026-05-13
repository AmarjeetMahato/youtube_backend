package com.youtube.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
public class ApiErrorResponse {
    private String message;
    private boolean success;
    private HttpStatus status;
    private Map<String, String> errors;
    private LocalDateTime timestamp;
}

package com.eazybytes.jobportal.dto;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponseDTO(
        String apiPath,
        HttpStatus errorCode,
        String errorMessage,
        LocalDateTime errorTime,
        List<String> details) {

    public ErrorResponseDTO(String apiPath, HttpStatus errorCode, String errorMessage, LocalDateTime errorTime) {
        this(apiPath, errorCode, errorMessage, errorTime, List.of());
    }
}

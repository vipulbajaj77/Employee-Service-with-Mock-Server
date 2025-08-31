package com.reliaquest.api.model;

import lombok.Data;

@Data
public class ErrorResponse {
    private String message;
    private String errorCode;
    private String timestamp;

    public ErrorResponse(String message, String errorCode) {
        this.message = message;
        this.errorCode = errorCode;
        this.timestamp = java.time.Instant.now().toString();
    }
}


package com.arnab.authentication.Authentication_Application_Backend.DTO;

import org.springframework.http.HttpStatus;

public record ErrorResponse(
        String errorMessage,
        HttpStatus status,
        boolean success
) {
}

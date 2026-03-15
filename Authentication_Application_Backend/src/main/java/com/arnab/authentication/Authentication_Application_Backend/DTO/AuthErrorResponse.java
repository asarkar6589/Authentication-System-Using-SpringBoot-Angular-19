package com.arnab.authentication.Authentication_Application_Backend.DTO;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public record AuthErrorResponse(
        int status,
        String error,
        String message,
        String path,
        OffsetDateTime timeStamp
) {
    public static AuthErrorResponse of(int status, String error, String message, String path) {
        return new AuthErrorResponse(status, error, message, path, OffsetDateTime.now(ZoneOffset.UTC));
    }
}

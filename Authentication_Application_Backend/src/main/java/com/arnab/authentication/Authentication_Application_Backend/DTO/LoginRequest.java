package com.arnab.authentication.Authentication_Application_Backend.DTO;

public record LoginRequest(
        String email,
        String password
) {
}

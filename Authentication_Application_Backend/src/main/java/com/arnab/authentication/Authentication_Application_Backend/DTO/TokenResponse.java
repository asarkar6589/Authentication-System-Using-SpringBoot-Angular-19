package com.arnab.authentication.Authentication_Application_Backend.DTO;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        Long expiry,
        String tokenType,
        UserDTO userDTO
) {
    public static TokenResponse of(String accessToken, String refreshToken, Long expiry, UserDTO userDTO) {
        return new TokenResponse(accessToken, refreshToken, expiry, "Bearer", userDTO);
    }
}

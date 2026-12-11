package com.novacode.gmud.dto.response;

public record AuthTokenResponseDto(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        String username,
        String role) {}

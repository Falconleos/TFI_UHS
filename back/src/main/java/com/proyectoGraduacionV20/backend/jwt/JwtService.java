package com.proyectoGraduacionV20.backend.jwt;

import java.util.UUID;

public interface JwtService {

    enum TokenType {
        ACCESS,
        REFRESH
    }

    String generateAccessToken(String username);

    String generateRefreshToken(String username, UUID jti);

    String extractUsername(String token);

    UUID extractJti(String token);

    boolean isTokenValid(String token, TokenType expectedType);
}
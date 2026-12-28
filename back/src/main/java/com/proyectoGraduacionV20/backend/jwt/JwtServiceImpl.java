package com.proyectoGraduacionV20.backend.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtServiceImpl implements JwtService {

    private static final String CLAIM_TYPE = "tokenType";

    private final Key signingKey;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtServiceImpl(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiration-ms}") long accessExpirationMs,
            @Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs
    ) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    @Override
    public String generateAccessToken(String username) {
        return buildToken(username, null, TokenType.ACCESS, accessExpirationMs);
    }

    @Override
    public String generateRefreshToken(String username, UUID jti) {
        return buildToken(username, jti, TokenType.REFRESH, refreshExpirationMs);
    }

    @Override
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    @Override
    public UUID extractJti(String token) {
        String jti = parseClaims(token).getId();
        return jti != null ? UUID.fromString(jti) : null;
    }

    @Override
    public boolean isTokenValid(String token, TokenType expectedType) {
        try {
            Claims claims = parseClaims(token);
            String subject = claims.getSubject();
            String type = claims.get(CLAIM_TYPE, String.class);
            Date expiration = claims.getExpiration();

            return subject != null && !subject.isBlank()
                    && expectedType.name().equals(type)
                    && expiration != null && expiration.after(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    private String buildToken(String username, UUID jti, TokenType type, long expirationMs) {
        Instant now = Instant.now();
        JwtBuilder builder = Jwts.builder()
                .setSubject(username)
                .claim(CLAIM_TYPE, type.name())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusMillis(expirationMs)))
                .signWith(signingKey, SignatureAlgorithm.HS256);

        if (jti != null) {
            builder.setId(jti.toString());
        }

        return builder.compact();
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
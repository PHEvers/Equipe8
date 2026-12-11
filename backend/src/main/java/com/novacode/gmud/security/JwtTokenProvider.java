package com.novacode.gmud.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import com.novacode.gmud.config.JwtProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class JwtTokenProvider {

    private static final String TOKEN_TYPE_CLAIM = "tokenType";
    private static final String ACCESS_TOKEN_TYPE = "ACCESS";
    private static final String REFRESH_TOKEN_TYPE = "REFRESH";

    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;

    public JwtTokenProvider(JwtProperties jwtProperties) {

        this.jwtProperties = jwtProperties;

        String secret = jwtProperties.getSecret();

        this.secretKey = Keys.hmacShaKeyFor(
            secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    public String createToken(String username, String role) {

        Date now = new Date();

        Date expiry = new Date(
            now.getTime() + jwtProperties.getExpirationMs()
        );

        return Jwts.builder()
            .subject(username)
            .claims(Map.of(
                "role", role,
                TOKEN_TYPE_CLAIM, ACCESS_TOKEN_TYPE
            ))
            .issuedAt(now)
            .expiration(expiry)
            .signWith(secretKey, Jwts.SIG.HS256)
            .compact();
    }

    public String createRefreshToken(String username) {

        Date now = new Date();

        Date expiry = new Date(
            now.getTime() + jwtProperties.getRefreshExpirationMs()
        );

        return Jwts.builder()
            .subject(username)
            .claim(TOKEN_TYPE_CLAIM, REFRESH_TOKEN_TYPE)
            .issuedAt(now)
            .expiration(expiry)
            .signWith(secretKey, Jwts.SIG.HS256)
            .compact();
    }

    public boolean validateToken(String token) {

        return parseClaims(token) != null;
    }

    public boolean validateAccessToken(String token) {

        Claims claims = parseClaims(token);
        return claims != null
                && ACCESS_TOKEN_TYPE.equals(claims.get(TOKEN_TYPE_CLAIM, String.class));
    }

    public boolean validateRefreshToken(String token) {

        Claims claims = parseClaims(token);
        return claims != null
                && REFRESH_TOKEN_TYPE.equals(claims.get(TOKEN_TYPE_CLAIM, String.class));
    }

    private Claims parseClaims(String token) {

        if (token == null || token.isBlank()) {
            return null;
        }

        try {
            return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public String getUsername(String token) {

        Claims claims = Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();

        return claims.getSubject();
    }

    public String resolveToken(HttpServletRequest request) {

        String bearerToken = request.getHeader("Authorization");

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        return null;
    }
}
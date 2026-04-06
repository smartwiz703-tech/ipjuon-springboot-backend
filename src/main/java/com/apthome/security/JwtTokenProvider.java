package com.apthome.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class JwtTokenProvider {

    private final SecretKey key;
    private final long adminExpiry;
    private final long residentExpiry;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.admin-expiry-ms:86400000}") long adminExpiry,
            @Value("${jwt.resident-expiry-ms:2592000000}") long residentExpiry) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.adminExpiry = adminExpiry;
        this.residentExpiry = residentExpiry;
    }

    public String createAdminToken(String userId, List<String> roles) {
        return Jwts.builder()
                .subject(userId)
                .claim("roles", roles)
                .claim("type", "ADMIN")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + adminExpiry))
                .signWith(key)
                .compact();
    }

    public String createResidentToken(String residentId) {
        return Jwts.builder()
                .subject(residentId)
                .claim("type", "RESIDENT")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + residentExpiry))
                .signWith(key)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
}

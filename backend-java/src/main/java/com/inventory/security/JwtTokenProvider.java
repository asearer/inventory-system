package com.inventory.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokenProvider {

    @Value("${app.jwt.secret:9a4f2c8d3b7e1f0g2h5i8j4k6l9m1n3o5p7q2r4s6t8u0v1w3x5y7z9a1b3c5d7e}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-milliseconds:3600000}") // 1 hour
    private long jwtExpirationInMs;
    
    @Value("${app.jwt.refresh-expiration-milliseconds:604800000}") // 7 days
    private long refreshExpirationInMs;

    // Generate Access Token
    public String generateToken(Authentication authentication) {
        String username = authentication.getName();
        return generateToken(username, jwtExpirationInMs);
    }

    public String generateToken(String username) {
        return generateToken(username, jwtExpirationInMs);
    }

    // Generate Refresh Token
    public String generateRefreshToken(String username) {
        return generateToken(username, refreshExpirationInMs);
    }

    private String generateToken(String username, long expiration) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(expiryDate)
                .signWith(key(), Jwts.SIG.HS256)
                .compact();
    }

    private SecretKey key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    public String getUsernameFromJWT(String token) {
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateToken(String authToken) {
        try {
            Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            // Log exception here
        }
        return false;
    }
}

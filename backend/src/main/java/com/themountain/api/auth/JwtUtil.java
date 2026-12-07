package com.themountain.api.auth;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private static final String SECRET = "the-mountain-secret-key-must-be-at-least-256-bits-long!!";
    private static final long EXPIRATION_MS = 24 * 60 * 60 * 1000L; // 24시간

    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    public String generateToken(String accountId, String email, String accountType) {
        return Jwts.builder()
                .setSubject(accountId)
                .claim("email", email)
                .claim("accountType", accountType)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String getAccountIdFromToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody().getSubject();
    }

}

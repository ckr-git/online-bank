package com.onlinebank.auth.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire-minutes}")
    private int expireMinutes;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long userId) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + expireMinutes * 60 * 1000L);

        return Jwts.builder()
                .subject(userId.toString())
                .issuedAt(now)
                .expiration(expire)
                .signWith(getKey())
                .compact();
    }

    public String generateAdminToken(Long userId, List<String> roles) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + expireMinutes * 60 * 1000L);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("userType", "ADMIN")
                .claim("roles", String.join(",", roles))
                .issuedAt(now)
                .expiration(expire)
                .signWith(getKey())
                .compact();
    }

    public Long getUserId(String token) {
        Claims claims = parseClaims(token);
        return Long.parseLong(claims.getSubject());
    }

    public String getUserType(String token) {
        Claims claims = parseClaims(token);
        String userType = claims.get("userType", String.class);
        return userType != null ? userType : "CUSTOMER";
    }

    public List<String> getRoles(String token) {
        Claims claims = parseClaims(token);
        String roles = claims.get("roles", String.class);
        if (roles == null || roles.isEmpty()) {
            return Collections.singletonList("ROLE_CUSTOMER");
        }
        return List.of(roles.split(","));
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}

package com.Ecomm.util;

import com.Ecomm.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.Getter;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class JwtUtil {

    private final String secretKey;
    private final Long accessTokenExpiry;

    public JwtUtil(
        @Value("${security.jwt.secretKey}") String secretKey,
        @Value("${security.jwt.accessTokenExpiration}") Long accessTokenExpiry)
    {
        this.secretKey = secretKey;
        this.accessTokenExpiry = accessTokenExpiry;
    }


    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }


    public String generateAccessToken(User user) {

        List<String> roles = user
            .getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .toList();

        return Jwts.builder()
            .id(UUID.randomUUID().toString())
            .subject(String.valueOf(user.getId()))
            .claims(Map.of(
                 "email", user.getEmail(),
                 "roles", roles
            ))
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + accessTokenExpiry))
            .signWith(getSigningKey())
            .compact();
    }

    private Claims parseClaims(String token) {
        return Jwts
            .parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public String getUserId(String token) {
        Claims claims = parseClaims(token);
        return claims.getSubject();
    }

    public String getJwtTokenId(String token) {
        Claims claims = parseClaims(token);
        return claims.getId();
    }

    public String extractUsername(String token) {

        Claims claims = parseClaims(token);
        return claims.get("email", String.class);
    }

    public List<String> getUserRoles(String token) {
        Claims claims = parseClaims(token);
        return (List<String>) claims.get("roles");
    }

    public Boolean isTokenExpired(String token) {
        Claims claims = parseClaims(token);
        return claims
            .getExpiration()
            .before(new Date());
    }

    public Boolean isValidToken(UserDetails userDetails, String token) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && (!isTokenExpired(token));
    }
}
package com.lab.booking.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long accessExpireMs;
    private final long refreshExpireMs;

    public JwtTokenProvider(@Value("${app.jwt.secret}") String secret,
                            @Value("${app.jwt.access-expire-ms}") long accessExpireMs,
                            @Value("${app.jwt.refresh-expire-ms}") long refreshExpireMs) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpireMs = accessExpireMs;
        this.refreshExpireMs = refreshExpireMs;
    }

    public String createAccessToken(LoginUser user) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + accessExpireMs);
        return Jwts.builder()
            .subject(String.valueOf(user.getId()))
            .claim("username", user.getUsername())
            .claim("role", user.getRole())
            .claim("type", "access")
            .issuedAt(now)
            .expiration(expire)
            .signWith(secretKey)
            .compact();
    }

    public String createRefreshToken(LoginUser user) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + refreshExpireMs);
        return Jwts.builder()
            .subject(String.valueOf(user.getId()))
            .claim("username", user.getUsername())
            .claim("role", user.getRole())
            .claim("type", "refresh")
            .issuedAt(now)
            .expiration(expire)
            .signWith(secretKey)
            .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public boolean isValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    public Authentication toAuthentication(String token) {
        Claims claims = parseClaims(token);
        LoginUser loginUser = new LoginUser(
            Long.parseLong(claims.getSubject()),
            claims.get("username", String.class),
            "",
            claims.get("role", String.class),
            true
        );
        return new UsernamePasswordAuthenticationToken(loginUser, token, loginUser.getAuthorities());
    }

    public long getRefreshExpireMs() {
        return refreshExpireMs;
    }
}

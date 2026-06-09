package com.example.lostfound.utils;

import com.example.lostfound.common.LoginUser;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
    private final SecretKey secretKey;
    private final long expireHours;

    public JwtUtil(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expire-hours}") long expireHours) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireHours = expireHours;
    }

    public String generate(LoginUser user) {
        Instant now = Instant.now();
        return Jwts.builder().subject(String.valueOf(user.getId())).claim("username", user.getUsername())
                .claim("nickname", user.getNickname()).claim("role", user.getRole()).issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(Duration.ofHours(expireHours)))).signWith(secretKey).compact();
    }

    public LoginUser parse(String token) {
        Claims c = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
        return new LoginUser(Long.valueOf(c.getSubject()), c.get("username", String.class),
                c.get("nickname", String.class), c.get("role", String.class));
    }
}

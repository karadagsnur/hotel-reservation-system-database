package com.grup21.otel.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey key;
    private final Duration sure;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes}") long dakika) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.sure = Duration.ofMinutes(dakika);
    }

    public String uret(String kullaniciAdi, String rol) {
        Instant simdi = Instant.now();

        return Jwts.builder()
                .subject(kullaniciAdi)
                .claim("rol", rol)
                .issuedAt(Date.from(simdi))
                .expiration(Date.from(simdi.plus(sure)))
                .signWith(key)
                .compact();
    }

    public Claims coz(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
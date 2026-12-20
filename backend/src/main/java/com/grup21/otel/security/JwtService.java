package com.grup21.otel.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey anahtar;
    private final Duration sure;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes}") long dakika) {
        this.anahtar = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.sure = Duration.ofMinutes(dakika);
    }

    public String tokenUret(String kullaniciAdi, String rol) {
        Instant simdi = Instant.now();
        return Jwts.builder()
                .subject(kullaniciAdi)
                .claim("rol", rol)
                .issuedAt(Date.from(simdi))
                .expiration(Date.from(simdi.plus(sure)))
                .signWith(anahtar)
                .compact();
    }

    // Imza yanlissa veya sure dolduysa JwtException firlatir
    public Claims tokenCoz(String token) {
        return Jwts.parser()
                .verifyWith(anahtar)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}

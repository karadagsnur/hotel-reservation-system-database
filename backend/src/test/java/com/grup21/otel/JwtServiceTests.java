package com.grup21.otel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grup21.otel.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTests {

    private static final String ANAHTAR = "yalnizca-test-icin-kullanilan-uzun-bir-anahtar";

    @Test
    void tokenUretilirVeCozulur() {
        JwtService servis = new JwtService(ANAHTAR, 10);
        Claims icerik = servis.tokenCoz(servis.tokenUret("nur_misafir", "misafir"));
        assertEquals("nur_misafir", icerik.getSubject());
        assertEquals("misafir", icerik.get("rol", String.class));
    }

    @Test
    void suresiDolanTokenReddedilir() {
        JwtService servis = new JwtService(ANAHTAR, -1);
        String token = servis.tokenUret("nur_misafir", "misafir");
        assertThrows(JwtException.class, () -> servis.tokenCoz(token));
    }

    @Test
    void baskaAnahtarlaImzalananTokenReddedilir() {
        String token = new JwtService("baska-bir-anahtar-en-az-otuz-iki-karakter", 10)
                .tokenUret("nur_misafir", "yonetici");
        JwtService servis = new JwtService(ANAHTAR, 10);
        assertThrows(JwtException.class, () -> servis.tokenCoz(token));
    }
    
}
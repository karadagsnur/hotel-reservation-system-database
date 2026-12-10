package com.grup21.otel.dto;

public record AuthResponse(

        String token,
        String kullaniciAdi,
        String rol

) {
}
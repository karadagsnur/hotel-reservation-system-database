package com.grup21.otel.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank
        String kullaniciAdi,

        @NotBlank
        String sifre

) {
}
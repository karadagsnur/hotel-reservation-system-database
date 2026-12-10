package com.grup21.otel.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank
        @Size(max = 50)
        String ad,

        @NotBlank
        @Size(max = 50)
        String soyad,

        @NotBlank
        @Size(max = 20)
        String tcPasaport,

        @Size(max = 20)
        String telefon,

        @NotBlank
        @Email
        @Size(max = 100)
        String email,

        @NotBlank
        @Size(max = 100)
        String kullaniciAdi,

        @NotBlank
        @Size(min = 8, max = 72)
        String sifre

) {
} 
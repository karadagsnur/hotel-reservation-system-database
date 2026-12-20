package com.grup21.otel.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record KayitRequest(
        @NotBlank @Size(max = 50) String ad,
        @NotBlank @Size(max = 50) String soyad,
        @NotBlank @Size(max = 20) String tcPasaport,
        @Size(max = 20) String telefon,
        @NotBlank @Email @Size(max = 100) String email,
        @NotNull @Past LocalDate dogumTarihi,
        @NotBlank @Size(min = 3, max = 100) String kullaniciAdi,
        @NotBlank @Size(min = 8, max = 50) String sifre
) {}
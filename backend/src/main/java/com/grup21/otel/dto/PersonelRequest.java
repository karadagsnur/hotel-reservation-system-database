package com.grup21.otel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PersonelRequest(
        @NotBlank @Size(max = 50) String ad,
        @NotBlank @Size(max = 50) String soyad,
        @NotBlank @Pattern(regexp = "resepsiyon|kat_gorevlisi|yonetici",
                message = "gorev resepsiyon, kat_gorevlisi veya yonetici olmalidir") String gorev,
        @Size(max = 20) String telefon,
        @NotNull @PastOrPresent LocalDate iseGirisTarihi
) {}
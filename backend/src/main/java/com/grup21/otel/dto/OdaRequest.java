package com.grup21.otel.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// durum bos birakilabilir; yonetici yalnizca "musait" veya "bakimda" secebilir.
// "dolu" ve "temizlikte" durumlarini trigger'lar kendisi ayarlar.
public record OdaRequest(
        @NotBlank @Size(max = 10) String odaNo,
        @NotNull @Min(0) @Max(100) Integer kat,
        @NotNull Long odaTipiId,
        @Pattern(regexp = "musait|bakimda", message = "durum yalnizca musait veya bakimda olabilir") String durum
) {}
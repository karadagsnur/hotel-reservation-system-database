package com.grup21.otel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SezonFiyatiRequest(
        @NotNull Long odaTipiId,
        @NotBlank @Size(max = 50) String sezonAdi,
        @NotNull LocalDate baslangic,
        @NotNull LocalDate bitis,
        @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal gecelikFiyat
) {}
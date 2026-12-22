package com.grup21.otel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record OdaTipiRequest(
        @NotBlank @Size(max = 50) String ad,
        @NotNull @Min(1) @Max(10) Integer kapasite,
        @Size(max = 255) String aciklama,
        @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal temelFiyat
) {}
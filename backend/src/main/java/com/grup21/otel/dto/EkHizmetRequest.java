package com.grup21.otel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EkHizmetRequest(
        @NotBlank @Size(max = 80) String ad,
        @NotNull @DecimalMin("0") BigDecimal birimFiyat
) {}
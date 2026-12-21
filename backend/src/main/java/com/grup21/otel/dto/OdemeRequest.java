package com.grup21.otel.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OdemeRequest(
        @NotNull @Positive BigDecimal tutar,
        @NotNull @Pattern(regexp = "nakit|kart|havale") String yontem
) {}
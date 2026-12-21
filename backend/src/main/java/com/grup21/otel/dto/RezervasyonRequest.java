package com.grup21.otel.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RezervasyonRequest(
        @NotNull Long odaId,
        @NotNull LocalDate girisTarihi,
        @NotNull LocalDate cikisTarihi,
        @NotNull @Min(1) Integer kisiSayisi
) {}
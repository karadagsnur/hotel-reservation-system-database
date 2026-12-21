package com.grup21.otel.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record HizmetEkleRequest(
        @NotNull Long hizmetId,
        @NotNull @Min(1) Integer adet
) {}
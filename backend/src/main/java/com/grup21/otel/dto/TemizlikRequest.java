package com.grup21.otel.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TemizlikRequest(
        @NotNull Long odaId,
        @NotNull Long personelId,
        @Size(max = 255) String notlar
) {}

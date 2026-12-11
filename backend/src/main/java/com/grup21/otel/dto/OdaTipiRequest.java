package com.grup21.otel.dto;

import jakarta.validation.constraints.*;

public record OdaTipiRequest(

        @NotBlank
        @Size(max = 50)
        String ad,

        @NotNull
        @Min(1)
        @Max(10)
        Integer kapasite,

        @Size(max = 255)
        String aciklama

) {
}
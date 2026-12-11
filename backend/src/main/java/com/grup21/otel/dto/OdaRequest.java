package com.grup21.otel.dto;

import com.grup21.otel.entity.OdaDurum;
import jakarta.validation.constraints.*;

public record OdaRequest(
        @NotBlank @Size(max = 10) String odaNo,
        @NotNull @Min(0) @Max(127) Integer kat,
        @NotNull @Positive Long odaTipiId,
        @NotNull OdaDurum durum
) {
}

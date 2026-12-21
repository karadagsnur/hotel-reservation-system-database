package com.grup21.otel.dto;

import java.math.BigDecimal;

public record BosOdaResponse(
        Long odaId,
        String odaNo,
        Integer kat,
        Long odaTipiId,
        String odaTipi,
        Integer kapasite,
        BigDecimal temelFiyat
) {}
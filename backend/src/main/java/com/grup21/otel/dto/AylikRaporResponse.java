package com.grup21.otel.dto;

import java.math.BigDecimal;

public record AylikRaporResponse(
        int yil,
        int ay,
        int gunSayisi,
        int odaSayisi,
        int toplamOdaGecesi,
        int doluOdaGecesi,
        BigDecimal dolulukYuzdesi,
        BigDecimal gelir
) {}
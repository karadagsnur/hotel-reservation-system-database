package com.grup21.otel.dto;

import java.math.BigDecimal;

// sp_konaklama_toplam_tutar prosedurunun sonucu
public record HesapResponse(
        Integer geceSayisi,
        BigDecimal odaTutari,
        BigDecimal hizmetTutari,
        BigDecimal toplam,
        BigDecimal odenen,
        BigDecimal kalan
) {}
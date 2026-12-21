package com.grup21.otel.dto;

import java.time.LocalDateTime;

// vw_oda_durum view'inin bir satiri
public record OdaDurumResponse(
        Long odaId,
        String odaNo,
        Integer kat,
        String odaTipi,
        String durum,
        LocalDateTime sonTemizlik
) {}
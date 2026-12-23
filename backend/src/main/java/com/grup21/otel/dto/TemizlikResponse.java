package com.grup21.otel.dto;

import java.time.LocalDateTime;

// odaDurumu: kayittan sonra odanin durumu (trigger "musait" yaptiysa burada gorunur)
public record TemizlikResponse(
        Long temizlikId,
        String odaNo,
        String personel,
        LocalDateTime temizlikZamani,
        String notlar,
        String durum,
        String odaDurumu
) {}

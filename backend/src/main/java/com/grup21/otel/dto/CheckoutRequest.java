package com.grup21.otel.dto;

import java.math.BigDecimal;

// Bilerek dogrulama yok: hatali deger sp_checkout icinde hata verip
// transaction'in geri alindigini (ROLLBACK) gostermek icin kullanilir.
public record CheckoutRequest(BigDecimal odemeTutari, String yontem) {}
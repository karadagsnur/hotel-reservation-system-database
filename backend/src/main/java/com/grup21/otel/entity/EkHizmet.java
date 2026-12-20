package com.grup21.otel.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "EkHizmet")
public class EkHizmet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hizmet_id")
    private Long hizmetId;

    @Column(name = "ad", nullable = false)
    private String ad;

    @Column(name = "birim_fiyat", nullable = false)
    private BigDecimal birimFiyat;

    public Long getHizmetId() { return hizmetId; }
    public void setHizmetId(Long hizmetId) { this.hizmetId = hizmetId; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public BigDecimal getBirimFiyat() { return birimFiyat; }
    public void setBirimFiyat(BigDecimal birimFiyat) { this.birimFiyat = birimFiyat; }
}
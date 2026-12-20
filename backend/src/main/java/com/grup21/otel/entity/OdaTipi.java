package com.grup21.otel.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "OdaTipi")
public class OdaTipi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oda_tipi_id")
    private Long odaTipiId;

    @Column(name = "ad", nullable = false)
    private String ad;

    @Column(name = "kapasite", nullable = false)
    private Integer kapasite;

    @Column(name = "aciklama")
    private String aciklama;

    @Column(name = "temel_fiyat", nullable = false)
    private BigDecimal temelFiyat;

    public Long getOdaTipiId() { return odaTipiId; }
    public void setOdaTipiId(Long odaTipiId) { this.odaTipiId = odaTipiId; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public Integer getKapasite() { return kapasite; }
    public void setKapasite(Integer kapasite) { this.kapasite = kapasite; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }

    public BigDecimal getTemelFiyat() { return temelFiyat; }
    public void setTemelFiyat(BigDecimal temelFiyat) { this.temelFiyat = temelFiyat; }
}
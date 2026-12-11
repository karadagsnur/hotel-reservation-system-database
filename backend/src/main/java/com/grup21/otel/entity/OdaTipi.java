package com.grup21.otel.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "OdaTipi")
public class OdaTipi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oda_tipi_id")
    private Long odaTipiId;

    @Column(name = "ad", nullable = false, unique = true, length = 50)
    private String ad;

    @Column(name = "kapasite", nullable = false)
    private Integer kapasite;

    @Column(name = "aciklama", length = 255)
    private String aciklama;

    public Long getOdaTipiId() {
        return odaTipiId;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public Integer getKapasite() {
        return kapasite;
    }

    public void setKapasite(Integer kapasite) {
        this.kapasite = kapasite;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}
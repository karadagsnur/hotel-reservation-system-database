package com.grup21.otel.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Oda")
public class Oda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oda_id")
    private Long odaId;

    @Column(name = "oda_no", nullable = false, unique = true, length = 10)
    private String odaNo;

    @Column(name = "kat", nullable = false)
    private Integer kat;

    @Column(name = "oda_tipi_id", nullable = false)
    private Long odaTipiId;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false)
    private OdaDurum durum;

    public Long getOdaId() {
        return odaId;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public Integer getKat() {
        return kat;
    }

    public void setKat(Integer kat) {
        this.kat = kat;
    }

    public Long getOdaTipiId() {
        return odaTipiId;
    }

    public void setOdaTipiId(Long odaTipiId) {
        this.odaTipiId = odaTipiId;
    }

    public OdaDurum getDurum() {
        return durum;
    }

    public void setDurum(OdaDurum durum) {
        this.durum = durum;
    }
}

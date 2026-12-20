package com.grup21.otel.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Oda")
public class Oda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oda_id")
    private Long odaId;

    @Column(name = "oda_no", nullable = false)
    private String odaNo;

    @Column(name = "kat", nullable = false)
    private Integer kat;

    @ManyToOne
    @JoinColumn(name = "oda_tipi_id", nullable = false)
    private OdaTipi odaTipi;

    @Column(name = "durum", nullable = false)
    private String durum = "musait";

    public Long getOdaId() { return odaId; }
    public void setOdaId(Long odaId) { this.odaId = odaId; }

    public String getOdaNo() { return odaNo; }
    public void setOdaNo(String odaNo) { this.odaNo = odaNo; }

    public Integer getKat() { return kat; }
    public void setKat(Integer kat) { this.kat = kat; }

    public OdaTipi getOdaTipi() { return odaTipi; }
    public void setOdaTipi(OdaTipi odaTipi) { this.odaTipi = odaTipi; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }
}
package com.grup21.otel.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "Misafir")
public class Misafir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "misafir_id")
    private Long misafirId;

    @Column(name = "ad", nullable = false)
    private String ad;

    @Column(name = "soyad", nullable = false)
    private String soyad;

    @Column(name = "tc_pasaport", nullable = false)
    private String tcPasaport;

    @Column(name = "telefon")
    private String telefon;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "dogum_tarihi", nullable = false)
    private LocalDate dogumTarihi;

    public Long getMisafirId() { return misafirId; }
    public void setMisafirId(Long misafirId) { this.misafirId = misafirId; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }

    public String getTcPasaport() { return tcPasaport; }
    public void setTcPasaport(String tcPasaport) { this.tcPasaport = tcPasaport; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getDogumTarihi() { return dogumTarihi; }
    public void setDogumTarihi(LocalDate dogumTarihi) { this.dogumTarihi = dogumTarihi; }
}
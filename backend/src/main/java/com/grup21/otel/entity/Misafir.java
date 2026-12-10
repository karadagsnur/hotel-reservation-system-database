package com.grup21.otel.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Misafir")
public class Misafir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "misafir_id")
    private Long misafirId;

    @Column(name = "ad", nullable = false, length = 50)
    private String ad;

    @Column(name = "soyad", nullable = false, length = 50)
    private String soyad;

    @Column(name = "tc_pasaport", nullable = false, unique = true, length = 20)
    private String tcPasaport;

    @Column(name = "telefon", length = 20)
    private String telefon;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    public Misafir() {
    }

    public Long getMisafirId() {
        return misafirId;
    }

    public void setMisafirId(Long misafirId) {
        this.misafirId = misafirId;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getTcPasaport() {
        return tcPasaport;
    }

    public void setTcPasaport(String tcPasaport) {
        this.tcPasaport = tcPasaport;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
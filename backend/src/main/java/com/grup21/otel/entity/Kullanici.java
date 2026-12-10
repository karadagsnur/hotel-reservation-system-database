package com.grup21.otel.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Kullanici")
public class Kullanici {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kullanici_id")
    private Long kullaniciId;

    @Column(name = "kullanici_adi", nullable = false, unique = true, length = 100)
    private String kullaniciAdi;

    @Column(name = "sifre_hash", nullable = false, length = 255)
    private String sifreHash;

    @Column(name = "rol", nullable = false)
    private String rol;

    @OneToOne
    @JoinColumn(name = "misafir_id", unique = true)
    private Misafir misafir;

    @OneToOne
    @JoinColumn(name = "personel_id", unique = true)
    private Personel personel;

    public Kullanici() {
    }

    public Long getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(Long kullaniciId) {
        this.kullaniciId = kullaniciId;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getSifreHash() {
        return sifreHash;
    }

    public void setSifreHash(String sifreHash) {
        this.sifreHash = sifreHash;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Misafir getMisafir() {
        return misafir;
    }

    public void setMisafir(Misafir misafir) {
        this.misafir = misafir;
    }

    public Personel getPersonel() {
        return personel;
    }

    public void setPersonel(Personel personel) {
        this.personel = personel;
    }
}
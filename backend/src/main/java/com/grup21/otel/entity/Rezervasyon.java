package com.grup21.otel.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Rezervasyon")
public class Rezervasyon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rezervasyon_id")
    private Long rezervasyonId;

    @ManyToOne
    @JoinColumn(name = "misafir_id", nullable = false)
    private Misafir misafir;

    @ManyToOne
    @JoinColumn(name = "oda_id", nullable = false)
    private Oda oda;

    @Column(name = "giris_tarihi", nullable = false)
    private LocalDate girisTarihi;

    @Column(name = "cikis_tarihi", nullable = false)
    private LocalDate cikisTarihi;

    @Column(name = "kisi_sayisi", nullable = false)
    private Integer kisiSayisi = 1;

    @Column(name = "durum", nullable = false)
    private String durum = "onaylandi";

    @Column(name = "olusturma_zamani", nullable = false, updatable = false)
    private LocalDateTime olusturmaZamani = LocalDateTime.now();

    public Long getRezervasyonId() { return rezervasyonId; }
    public void setRezervasyonId(Long rezervasyonId) { this.rezervasyonId = rezervasyonId; }

    public Misafir getMisafir() { return misafir; }
    public void setMisafir(Misafir misafir) { this.misafir = misafir; }

    public Oda getOda() { return oda; }
    public void setOda(Oda oda) { this.oda = oda; }

    public LocalDate getGirisTarihi() { return girisTarihi; }
    public void setGirisTarihi(LocalDate girisTarihi) { this.girisTarihi = girisTarihi; }

    public LocalDate getCikisTarihi() { return cikisTarihi; }
    public void setCikisTarihi(LocalDate cikisTarihi) { this.cikisTarihi = cikisTarihi; }

    public Integer getKisiSayisi() { return kisiSayisi; }
    public void setKisiSayisi(Integer kisiSayisi) { this.kisiSayisi = kisiSayisi; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }

    public LocalDateTime getOlusturmaZamani() { return olusturmaZamani; }
    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) { this.olusturmaZamani = olusturmaZamani; }
}
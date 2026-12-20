package com.grup21.otel.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "KonaklamaHizmeti")
public class KonaklamaHizmeti {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "konaklama_id", nullable = false)
    private Konaklama konaklama;

    @ManyToOne
    @JoinColumn(name = "hizmet_id", nullable = false)
    private EkHizmet hizmet;

    @Column(name = "adet", nullable = false)
    private Integer adet = 1;

    @Column(name = "tarih", nullable = false)
    private LocalDate tarih = LocalDate.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Konaklama getKonaklama() { return konaklama; }
    public void setKonaklama(Konaklama konaklama) { this.konaklama = konaklama; }

    public EkHizmet getHizmet() { return hizmet; }
    public void setHizmet(EkHizmet hizmet) { this.hizmet = hizmet; }

    public Integer getAdet() { return adet; }
    public void setAdet(Integer adet) { this.adet = adet; }

    public LocalDate getTarih() { return tarih; }
    public void setTarih(LocalDate tarih) { this.tarih = tarih; }
}
package com.grup21.otel.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Odeme")
public class Odeme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "odeme_id")
    private Long odemeId;

    @ManyToOne
    @JoinColumn(name = "konaklama_id", nullable = false)
    private Konaklama konaklama;

    @Column(name = "tutar", nullable = false)
    private BigDecimal tutar;

    @Column(name = "yontem", nullable = false)
    private String yontem;

    @Column(name = "tarih", nullable = false)
    private LocalDateTime tarih = LocalDateTime.now();

    public Long getOdemeId() { return odemeId; }
    public void setOdemeId(Long odemeId) { this.odemeId = odemeId; }

    public Konaklama getKonaklama() { return konaklama; }
    public void setKonaklama(Konaklama konaklama) { this.konaklama = konaklama; }

    public BigDecimal getTutar() { return tutar; }
    public void setTutar(BigDecimal tutar) { this.tutar = tutar; }

    public String getYontem() { return yontem; }
    public void setYontem(String yontem) { this.yontem = yontem; }

    public LocalDateTime getTarih() { return tarih; }
    public void setTarih(LocalDateTime tarih) { this.tarih = tarih; }
}
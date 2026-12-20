package com.grup21.otel.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "SezonFiyati")
public class SezonFiyati {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sezon_id")
    private Long sezonId;

    @ManyToOne
    @JoinColumn(name = "oda_tipi_id", nullable = false)
    private OdaTipi odaTipi;

    @Column(name = "sezon_adi", nullable = false)
    private String sezonAdi;

    @Column(name = "baslangic", nullable = false)
    private LocalDate baslangic;

    @Column(name = "bitis", nullable = false)
    private LocalDate bitis;

    @Column(name = "gecelik_fiyat", nullable = false)
    private BigDecimal gecelikFiyat;

    public Long getSezonId() { return sezonId; }
    public void setSezonId(Long sezonId) { this.sezonId = sezonId; }

    public OdaTipi getOdaTipi() { return odaTipi; }
    public void setOdaTipi(OdaTipi odaTipi) { this.odaTipi = odaTipi; }

    public String getSezonAdi() { return sezonAdi; }
    public void setSezonAdi(String sezonAdi) { this.sezonAdi = sezonAdi; }

    public LocalDate getBaslangic() { return baslangic; }
    public void setBaslangic(LocalDate baslangic) { this.baslangic = baslangic; }

    public LocalDate getBitis() { return bitis; }
    public void setBitis(LocalDate bitis) { this.bitis = bitis; }

    public BigDecimal getGecelikFiyat() { return gecelikFiyat; }
    public void setGecelikFiyat(BigDecimal gecelikFiyat) { this.gecelikFiyat = gecelikFiyat; }
}
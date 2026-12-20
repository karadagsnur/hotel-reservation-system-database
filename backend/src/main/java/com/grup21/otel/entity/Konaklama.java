package com.grup21.otel.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Konaklama")
public class Konaklama {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "konaklama_id")
    private Long konaklamaId;

    @OneToOne
    @JoinColumn(name = "rezervasyon_id", nullable = false)
    private Rezervasyon rezervasyon;

    @ManyToOne
    @JoinColumn(name = "personel_id", nullable = false)
    private Personel personel;

    @Column(name = "checkin_zamani", nullable = false)
    private LocalDateTime checkinZamani = LocalDateTime.now();

    @Column(name = "checkout_zamani")
    private LocalDateTime checkoutZamani;

    @Column(name = "durum", nullable = false)
    private String durum = "devam";

    public Long getKonaklamaId() { return konaklamaId; }
    public void setKonaklamaId(Long konaklamaId) { this.konaklamaId = konaklamaId; }

    public Rezervasyon getRezervasyon() { return rezervasyon; }
    public void setRezervasyon(Rezervasyon rezervasyon) { this.rezervasyon = rezervasyon; }

    public Personel getPersonel() { return personel; }
    public void setPersonel(Personel personel) { this.personel = personel; }

    public LocalDateTime getCheckinZamani() { return checkinZamani; }
    public void setCheckinZamani(LocalDateTime checkinZamani) { this.checkinZamani = checkinZamani; }

    public LocalDateTime getCheckoutZamani() { return checkoutZamani; }
    public void setCheckoutZamani(LocalDateTime checkoutZamani) { this.checkoutZamani = checkoutZamani; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }
}
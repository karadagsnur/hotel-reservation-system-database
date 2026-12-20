package com.grup21.otel.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "TemizlikKaydi")
public class TemizlikKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "temizlik_id")
    private Long temizlikId;

    @ManyToOne
    @JoinColumn(name = "oda_id", nullable = false)
    private Oda oda;

    @ManyToOne
    @JoinColumn(name = "personel_id", nullable = false)
    private Personel personel;

    @Column(name = "temizlik_zamani", nullable = false)
    private LocalDateTime temizlikZamani = LocalDateTime.now();

    @Column(name = "notlar")
    private String notlar;

    @Column(name = "durum", nullable = false)
    private String durum = "tamamlandi";

    public Long getTemizlikId() { return temizlikId; }
    public void setTemizlikId(Long temizlikId) { this.temizlikId = temizlikId; }

    public Oda getOda() { return oda; }
    public void setOda(Oda oda) { this.oda = oda; }

    public Personel getPersonel() { return personel; }
    public void setPersonel(Personel personel) { this.personel = personel; }

    public LocalDateTime getTemizlikZamani() { return temizlikZamani; }
    public void setTemizlikZamani(LocalDateTime temizlikZamani) { this.temizlikZamani = temizlikZamani; }

    public String getNotlar() { return notlar; }
    public void setNotlar(String notlar) { this.notlar = notlar; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }
}
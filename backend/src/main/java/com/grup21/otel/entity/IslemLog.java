package com.grup21.otel.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.time.LocalDateTime;

@Entity
@Immutable
@Table(name = "IslemLog")
public class IslemLog {

    @Id
    @Column(name = "log_id")
    private Long logId;

    @Column(name = "tablo_adi")
    private String tabloAdi;

    @Column(name = "kayit_id")
    private Long kayitId;

    @Column(name = "islem")
    private String islem;

    @Column(name = "eski_deger")
    private String eskiDeger;

    @Column(name = "yeni_deger")
    private String yeniDeger;

    @Column(name = "islem_zamani")
    private LocalDateTime islemZamani;

    public Long getLogId() { return logId; }
    public String getTabloAdi() { return tabloAdi; }
    public Long getKayitId() { return kayitId; }
    public String getIslem() { return islem; }
    public String getEskiDeger() { return eskiDeger; }
    public String getYeniDeger() { return yeniDeger; }
    public LocalDateTime getIslemZamani() { return islemZamani; }
}
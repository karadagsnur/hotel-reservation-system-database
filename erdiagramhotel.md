```mermaid
erDiagram

    OdaTipi {
        INT oda_tipi_id PK
        VARCHAR ad
        TINYINT kapasite
        VARCHAR aciklama
    }

    EkHizmet {
        INT hizmet_id PK
        VARCHAR ad
        DECIMAL birim_fiyat
    }

    Misafir {
        INT misafir_id PK
        VARCHAR ad
        VARCHAR soyad
        VARCHAR tc_pasaport UK
        VARCHAR telefon
        VARCHAR email UK
    }

    Personel {
        INT personel_id PK
        VARCHAR ad
        VARCHAR soyad
        VARCHAR gorev
        VARCHAR telefon
    }

    Oda {
        INT oda_id PK
        VARCHAR oda_no UK
        TINYINT kat
        INT oda_tipi_id FK
        ENUM durum
    }

    SezonFiyati {
        INT sezon_id PK
        INT oda_tipi_id FK
        VARCHAR sezon_adi
        DATE baslangic
        DATE bitis
        DECIMAL gecelik_fiyat
    }

    Kullanici {
        INT kullanici_id PK
        VARCHAR kullanici_adi UK
        VARCHAR sifre_hash
        ENUM rol
        INT misafir_id FK
        INT personel_id FK
    }

    Rezervasyon {
        INT rezervasyon_id PK
        INT misafir_id FK
        INT oda_id FK
        DATE giris_tarihi
        DATE cikis_tarihi
        ENUM durum
    }

    Konaklama {
        INT konaklama_id PK
        INT rezervasyon_id FK
        DATETIME checkin_zamani
        DATETIME checkout_zamani
        ENUM durum
    }

    KonaklamaHizmeti {
        INT id PK
        INT konaklama_id FK
        INT hizmet_id FK
        SMALLINT adet
        DATE tarih
    }

    Odeme {
        INT odeme_id PK
        INT konaklama_id FK
        DECIMAL tutar
        ENUM yontem
        DATETIME tarih
    }

    TemizlikKaydi {
        INT temizlik_id PK
        INT oda_id FK
        INT personel_id FK
        DATETIME temizlik_zamani
        VARCHAR notlar
    }

    IslemLog {
        BIGINT log_id PK
        VARCHAR tablo_adi
        INT kayit_id
        ENUM islem
        JSON eski_deger
        JSON yeni_deger
    }

    OdaTipi ||--o{ Oda : siniflandirir
    OdaTipi ||--o{ SezonFiyati : fiyatlandirilir
    Misafir ||--o| Kullanici : hesabi
    Personel ||--o| Kullanici : hesabi
    Misafir ||--o{ Rezervasyon : yapar
    Oda ||--o{ Rezervasyon : ayrilir
    Rezervasyon ||--o| Konaklama : olusturur
    Konaklama ||--o{ KonaklamaHizmeti : kullanir
    EkHizmet ||--o{ KonaklamaHizmeti : sunulur
    Konaklama ||--o{ Odeme : odeme_alir
    Oda ||--o{ TemizlikKaydi : temizlenir
    Personel ||--o{ TemizlikKaydi : gerceklestirir
```


--  Tasarım kuralları
--   * 13 tablo, en az 3NF (ayrıntı: docs/normalizasyon)
--   * Tablo adları PascalCase, sütun adları snake_case ve ASCII
--     (Linux'ta tablo adları büyük/küçük harfe duyarlıdır, hep aynı yaz)
--   * Tarih aralıklarında giriş dahil, çıkış hariçtir: [giris, cikis)
--     Çakışma koşulu: yeniGiris < mevcutCikis AND yeniCikis > mevcutGiris
--   * SezonFiyati'nda baslangic ve bitis ikisi de DAHİLDİR
--   * Silme işlemlerinde varsayılan RESTRICT: bağlı kaydı olan satır silinemez
-- =====================================================================
CREATE DATABASE IF NOT EXISTS otel_rezervasyon
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_turkish_ci;

USE otel_rezervasyon;
SET NAMES utf8mb4;

-- Yeniden çalıştırılabilsin diye önce tabloları (bağımlıdan bağımsıza) sil
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS IslemLog;
DROP TABLE IF EXISTS TemizlikKaydi;
DROP TABLE IF EXISTS Odeme;
DROP TABLE IF EXISTS KonaklamaHizmeti;
DROP TABLE IF EXISTS Konaklama;
DROP TABLE IF EXISTS Rezervasyon;
DROP TABLE IF EXISTS Kullanici;
DROP TABLE IF EXISTS Personel;
DROP TABLE IF EXISTS Misafir;
DROP TABLE IF EXISTS SezonFiyati;
DROP TABLE IF EXISTS Oda;
DROP TABLE IF EXISTS EkHizmet;
DROP TABLE IF EXISTS OdaTipi;
SET FOREIGN_KEY_CHECKS = 1;


-- =====================================================================
--  BÖLÜM 1: Bağımsız (başka tabloya FK vermeyen) tablolar
-- =====================================================================

-- 1) OdaTipi: Tek, Çift, Aile, Suit vb.
CREATE TABLE OdaTipi (
    oda_tipi_id  INT UNSIGNED     NOT NULL AUTO_INCREMENT,
    ad           VARCHAR(50)      NOT NULL,
    kapasite     TINYINT UNSIGNED NOT NULL,
    aciklama     VARCHAR(255)     NULL,
    temel_fiyat  DECIMAL(10,2)    NOT NULL,
    CONSTRAINT pk_oda_tipi          PRIMARY KEY (oda_tipi_id),
    CONSTRAINT uq_oda_tipi_ad       UNIQUE (ad),
    CONSTRAINT ck_oda_tipi_kapasite CHECK (kapasite BETWEEN 1 AND 10),
    CONSTRAINT ck_oda_tipi_fiyat    CHECK (temel_fiyat > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- 2) EkHizmet: Kahvaltı, spa, çamaşır vb. ve birim fiyatı
CREATE TABLE EkHizmet (
    hizmet_id    INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    ad           VARCHAR(80)   NOT NULL,
    birim_fiyat  DECIMAL(10,2) NOT NULL,
    CONSTRAINT pk_ek_hizmet      PRIMARY KEY (hizmet_id),
    CONSTRAINT uq_ek_hizmet_ad   UNIQUE (ad),
    CONSTRAINT ck_ek_hizmet_fiyat CHECK (birim_fiyat >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- 3) Misafir: oteli kullanan kişi (iletişim ve kimlik bilgisi)
CREATE TABLE Misafir (
    misafir_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    ad           VARCHAR(50)  NOT NULL,
    soyad        VARCHAR(50)  NOT NULL,
    tc_pasaport  VARCHAR(20)  NOT NULL,
    telefon      VARCHAR(20)  NULL,
    email        VARCHAR(100) COLLATE utf8mb4_0900_ai_ci NOT NULL,
    dogum_tarihi  DATE         NOT NULL,
    CONSTRAINT pk_misafir             PRIMARY KEY (misafir_id),
    CONSTRAINT uq_misafir_tc_pasaport UNIQUE (tc_pasaport),
    CONSTRAINT uq_misafir_email       UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- 4) Personel: otel çalışanları (resepsiyon, kat hizmetleri, yönetim)
CREATE TABLE Personel (
    personel_id  INT UNSIGNED NOT NULL AUTO_INCREMENT,
    ad           VARCHAR(50)  NOT NULL,
    soyad        VARCHAR(50)  NOT NULL,
    gorev             ENUM('resepsiyon','kat_gorevlisi','yonetici') NOT NULL,
    telefon      VARCHAR(20)  NULL,
    ise_giris_tarihi  DATE         NOT NULL,
    CONSTRAINT pk_personel PRIMARY KEY (personel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;


-- =====================================================================
--  BÖLÜM 2: Oda yönetimi
-- =====================================================================

-- 5) Oda: fiziksel oda. durum alanı trigger'larla güncellenir.
CREATE TABLE Oda (
    oda_id       INT UNSIGNED NOT NULL AUTO_INCREMENT,
    oda_no       VARCHAR(10)  NOT NULL,
    kat          TINYINT      NOT NULL,
    oda_tipi_id  INT UNSIGNED NOT NULL,
    durum        ENUM('musait','dolu','temizlikte','bakimda') NOT NULL DEFAULT 'musait',
    CONSTRAINT pk_oda           PRIMARY KEY (oda_id),
    CONSTRAINT uq_oda_no        UNIQUE (oda_no),
    CONSTRAINT ck_oda_kat       CHECK (kat >= 0),
    CONSTRAINT fk_oda_oda_tipi  FOREIGN KEY (oda_tipi_id) REFERENCES OdaTipi (oda_tipi_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- 6) SezonFiyati: oda TİPİNE göre sezon aralığı ve gecelik fiyat
--    (fiyat odaya değil tipe bağlıdır, böylece her odada tekrarlanmaz)
--    Aynı tip için sezon aralıklarının çakışmaması ayrıca trigger ile
--    korunabilir (isteğe bağlı iyileştirme).
CREATE TABLE SezonFiyati (
    sezon_id       INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    oda_tipi_id    INT UNSIGNED  NOT NULL,
    sezon_adi      VARCHAR(50)   NOT NULL,
    baslangic      DATE          NOT NULL,
    bitis          DATE          NOT NULL,
    gecelik_fiyat  DECIMAL(10,2) NOT NULL,
    CONSTRAINT pk_sezon_fiyati        PRIMARY KEY (sezon_id),
    CONSTRAINT uq_sezon_tip_baslangic UNIQUE (oda_tipi_id, baslangic),
    CONSTRAINT ck_sezon_tarih         CHECK (bitis >= baslangic),
    CONSTRAINT ck_sezon_fiyat         CHECK (gecelik_fiyat > 0),
    CONSTRAINT fk_sezon_oda_tipi      FOREIGN KEY (oda_tipi_id) REFERENCES OdaTipi (oda_tipi_id),
    INDEX idx_sezon_tip_tarih (oda_tipi_id, baslangic, bitis)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;


-- =====================================================================
--  BÖLÜM 3: Kullanıcı hesapları
-- =====================================================================

-- 7) Kullanici: giriş bilgisi + rol. Kişi bilgisi burada TUTULMAZ:
--    misafir rolü Misafir'e, resepsiyon/yönetici rolü Personel'e bağlanır.
--    Kural (CHECK): misafir_id ile personel_id'nin tam olarak biri dolu olur.
CREATE TABLE Kullanici (
    kullanici_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    kullanici_adi  VARCHAR(100) COLLATE utf8mb4_0900_ai_ci NOT NULL,
    sifre_hash     VARCHAR(255) NOT NULL,
    rol            ENUM('misafir','resepsiyon','yonetici') NOT NULL,
    misafir_id     INT UNSIGNED NULL,
    personel_id    INT UNSIGNED NULL,
    CONSTRAINT pk_kullanici          PRIMARY KEY (kullanici_id),
    CONSTRAINT uq_kullanici_adi      UNIQUE (kullanici_adi),
    CONSTRAINT uq_kullanici_misafir  UNIQUE (misafir_id),
    CONSTRAINT uq_kullanici_personel UNIQUE (personel_id),
    CONSTRAINT ck_kullanici_rol_baglanti CHECK (
        (rol = 'misafir' AND misafir_id IS NOT NULL AND personel_id IS NULL)
        OR
        (rol IN ('resepsiyon','yonetici') AND personel_id IS NOT NULL AND misafir_id IS NULL)
    ),
    CONSTRAINT fk_kullanici_misafir  FOREIGN KEY (misafir_id)  REFERENCES Misafir (misafir_id),
    CONSTRAINT fk_kullanici_personel FOREIGN KEY (personel_id) REFERENCES Personel (personel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;


-- =====================================================================
--  BÖLÜM 4: Rezervasyon ve konaklama süreci
-- =====================================================================

-- 8) Rezervasyon: ileriye dönük niyet (planlanan tarihler)
--    Çakışma kontrolü 02_triggers.sql içindeki trigger ile yapılır.
--    Bileşik indeks hem FK (oda_id) hem de çakışma sorgusu için kullanılır.
CREATE TABLE Rezervasyon (
    rezervasyon_id    INT UNSIGNED NOT NULL AUTO_INCREMENT,
    misafir_id        INT UNSIGNED NOT NULL,
    oda_id            INT UNSIGNED NOT NULL,
    giris_tarihi      DATE         NOT NULL,
    cikis_tarihi      DATE         NOT NULL,
    kisi_sayisi       TINYINT UNSIGNED NOT NULL DEFAULT 1,
    durum             ENUM('beklemede','onaylandi','konaklamada','tamamlandi','iptal')
                      NOT NULL DEFAULT 'onaylandi',
    olusturma_zamani  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_rezervasyon        PRIMARY KEY (rezervasyon_id),
    CONSTRAINT ck_rezervasyon_tarih  CHECK (cikis_tarihi > giris_tarihi),
    CONSTRAINT fk_rezervasyon_misafir FOREIGN KEY (misafir_id) REFERENCES Misafir (misafir_id),
    CONSTRAINT fk_rezervasyon_oda     FOREIGN KEY (oda_id)     REFERENCES Oda (oda_id),
    INDEX idx_rezervasyon_oda_tarih (oda_id, giris_tarihi, cikis_tarihi)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- 9) Konaklama: gerçekleşen check-in / check-out kaydı
--    Bir rezervasyondan en fazla bir konaklama doğar (UNIQUE).
--    Oda bilgisi rezervasyon üzerinden gelir, burada tekrar edilmez.
CREATE TABLE Konaklama (
    konaklama_id     INT UNSIGNED NOT NULL AUTO_INCREMENT,
    rezervasyon_id   INT UNSIGNED NOT NULL,
    personel_id      INT UNSIGNED NOT NULL,
    checkin_zamani   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    checkout_zamani  DATETIME     NULL,
    durum            ENUM('devam','tamamlandi') NOT NULL DEFAULT 'devam',
    CONSTRAINT pk_konaklama             PRIMARY KEY (konaklama_id),
    CONSTRAINT uq_konaklama_rezervasyon UNIQUE (rezervasyon_id),
    CONSTRAINT ck_konaklama_zaman       CHECK (checkout_zamani IS NULL OR checkout_zamani >= checkin_zamani),
    CONSTRAINT ck_konaklama_durum       CHECK (
        (durum = 'devam'      AND checkout_zamani IS NULL)
        OR
        (durum = 'tamamlandi' AND checkout_zamani IS NOT NULL)
    ),
    CONSTRAINT fk_konaklama_rezervasyon FOREIGN KEY (rezervasyon_id) REFERENCES Rezervasyon (rezervasyon_id),
    CONSTRAINT fk_konaklama_personel    FOREIGN KEY (personel_id)    REFERENCES Personel (personel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- 10) KonaklamaHizmeti: Konaklama ile EkHizmet arasındaki çoka-çok ilişkinin
--     ara tablosu. Kaç adet ve hangi gün alındığı burada tutulur.
CREATE TABLE KonaklamaHizmeti (
    id            INT UNSIGNED      NOT NULL AUTO_INCREMENT,
    konaklama_id  INT UNSIGNED      NOT NULL,
    hizmet_id     INT UNSIGNED      NOT NULL,
    adet          SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    tarih         DATE              NOT NULL,
    CONSTRAINT pk_konaklama_hizmeti   PRIMARY KEY (id),
    CONSTRAINT ck_konaklama_hizmet_adet CHECK (adet > 0),
    CONSTRAINT fk_kh_konaklama FOREIGN KEY (konaklama_id) REFERENCES Konaklama (konaklama_id),
    CONSTRAINT fk_kh_hizmet    FOREIGN KEY (hizmet_id)    REFERENCES EkHizmet (hizmet_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- 11) Odeme: bir konaklamaya yapılan ödemeler (kısmi ödeme de olabilir)
--     Toplam borç burada saklanmaz, sp_konaklama_toplam_tutar ile hesaplanır.
CREATE TABLE Odeme (
    odeme_id      INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    konaklama_id  INT UNSIGNED  NOT NULL,
    tutar         DECIMAL(10,2) NOT NULL,
    yontem        ENUM('nakit','kart','havale') NOT NULL,
    tarih         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_odeme        PRIMARY KEY (odeme_id),
    CONSTRAINT ck_odeme_tutar  CHECK (tutar > 0),
    CONSTRAINT fk_odeme_konaklama FOREIGN KEY (konaklama_id) REFERENCES Konaklama (konaklama_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;


-- =====================================================================
--  BÖLÜM 5: Temizlik ve denetim kaydı
-- =====================================================================

-- 12) TemizlikKaydi: hangi oda, ne zaman, hangi personel tarafından temizlendi
CREATE TABLE TemizlikKaydi (
    temizlik_id      INT UNSIGNED NOT NULL AUTO_INCREMENT,
    oda_id           INT UNSIGNED NOT NULL,
    personel_id      INT UNSIGNED NOT NULL,
    temizlik_zamani  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notlar           VARCHAR(255) NULL,
    durum            ENUM('bekliyor','tamamlandi') NOT NULL DEFAULT 'tamamlandi',
    CONSTRAINT pk_temizlik_kaydi  PRIMARY KEY (temizlik_id),
    CONSTRAINT fk_temizlik_oda     FOREIGN KEY (oda_id)      REFERENCES Oda (oda_id),
    CONSTRAINT fk_temizlik_personel FOREIGN KEY (personel_id) REFERENCES Personel (personel_id),
    INDEX idx_temizlik_oda_zaman (oda_id, temizlik_zamani)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- 13) IslemLog: trigger'ların yazdığı değişiklik günlüğü.
--     Bilerek hiçbir tabloya FK ile bağlanmaz: kayıt silinse bile günlük kalır.
--     eski_deger / yeni_deger bir denetim kaydı olduğu için JSON olarak tutulur.
CREATE TABLE IslemLog (
    log_id        BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    tablo_adi     VARCHAR(50)     NOT NULL,
    kayit_id      INT UNSIGNED    NOT NULL,
    islem         ENUM('INSERT','UPDATE','DELETE') NOT NULL,
    eski_deger    JSON            NULL,
    yeni_deger    JSON            NULL,
    islem_zamani  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_islem_log PRIMARY KEY (log_id),
    INDEX idx_log_tablo_kayit (tablo_adi, kayit_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;


-- =====================================================================
--  Kontrol: 13 tablo oluşmuş olmalı
-- =====================================================================
SELECT COUNT(*) AS tablo_sayisi
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = 'BASE TABLE';

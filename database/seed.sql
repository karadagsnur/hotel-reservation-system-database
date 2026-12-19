-- ============================================================================
-- Dosya: seed.sql
-- Veritabani: otel_rezervasyon
-- Aciklama: Ornek (demo) veri
-- Calistirma sirasi: hotel_schema.sql -> triggers.sql -> prosedurler
--                    -> views.sql -> seed.sql
-- Not: TRUNCATE trigger tetiklemez; asagidaki INSERT'ler ise tetikler
--      (cakisma kontrolu, check-in oda/rezervasyon durumu, IslemLog).
-- ============================================================================

USE otel_rezervasyon;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE IslemLog;
TRUNCATE TABLE TemizlikKaydi;
TRUNCATE TABLE Odeme;
TRUNCATE TABLE KonaklamaHizmeti;
TRUNCATE TABLE Konaklama;
TRUNCATE TABLE Rezervasyon;
TRUNCATE TABLE Kullanici;
TRUNCATE TABLE SezonFiyati;
TRUNCATE TABLE Oda;
TRUNCATE TABLE Personel;
TRUNCATE TABLE Misafir;
TRUNCATE TABLE EkHizmet;
TRUNCATE TABLE OdaTipi;

SET FOREIGN_KEY_CHECKS = 1;

-- 1. OdaTipi (temel_fiyat: gecerli sezon bulunmadiginda kullanilan gecelik fiyat)
INSERT INTO OdaTipi (ad, kapasite, aciklama, temel_fiyat) VALUES
('Standart', 2, 'Cift kisilik veya iki tek kisilik yatakli standart oda', 2050.00),
('Aile',     4, 'Genis aile odasi',                                       3500.00),
('Suit',     3, 'Oturma alanli suit oda',                                 4200.00);

-- 2. EkHizmet
INSERT INTO EkHizmet (ad, birim_fiyat) VALUES
('Kahvalti',            450.00),
('Havalimani Transfer', 900.00),
('SPA',                1500.00),
('Camasir Yikama',      350.00);

-- 3. Misafir (dogum_tarihi demo verisidir)
INSERT INTO Misafir (ad, soyad, tc_pasaport, telefon, email, dogum_tarihi) VALUES
('Sahil Deniz', 'Sezgin',  '12345678901', '+905055550101', 'sahil.sezgin@example.com',   '1992-04-18'),
('Nur',         'Karadag', '23456789012', '+905065550102', 'nur.karadag@example.com',    '1995-09-02'),
('Furkan Can',  'Ozdemir', '34567890123', '+905075550103', 'furkan.ozdemir@example.com', '1988-01-27');

-- 4. Personel (gorev: 'resepsiyon','kat_gorevlisi','yonetici')
INSERT INTO Personel (ad, soyad, gorev, telefon, ise_giris_tarihi) VALUES
('Sefa',       'Demir',    'resepsiyon',    '+905325550201', '2022-03-01'),
('Hayrunnisa', 'Sancar',   'yonetici',      '+905335550202', '2019-09-15'),
('Beyza',      'Balpetek', 'kat_gorevlisi', '+905345550203', '2023-05-10');

-- 5. Oda (durum: 'musait','dolu','temizlikte','bakimda')
--    102 burada 'musait' girilir; check-in trigger'i (Konaklama #1) 'dolu' yapar.
INSERT INTO Oda (oda_no, kat, oda_tipi_id, durum) VALUES
('101', 1, 1, 'musait'),
('102', 1, 1, 'musait'),
('201', 2, 2, 'musait'),
('202', 2, 3, 'temizlikte'),
('301', 3, 3, 'bakimda');

-- 6. SezonFiyati (baslangic ve bitis dahil)
INSERT INTO SezonFiyati (oda_tipi_id, sezon_adi, baslangic, bitis, gecelik_fiyat) VALUES
(1, 'Kis Sezonu', '2026-12-01', '2027-02-28', 2800.00),
(1, 'Yaz Sezonu', '2026-06-01', '2026-08-31', 4200.00),
(2, 'Kis Sezonu', '2026-12-01', '2027-02-28', 4600.00),
(3, 'Kis Sezonu', '2026-12-01', '2027-02-28', 5400.00);

-- 7. Kullanici (ck_kullanici_rol_baglanti uyumlu; hepsinin demo sifresi: demo1234)
SET @demo_hash = '$2a$10$QB20CzwRDIIaWQX7m.trQeKVIo0y/gGt8vB7b1HGCGgn9YMqLWCY.';
INSERT INTO Kullanici (kullanici_adi, sifre_hash, rol, misafir_id, personel_id) VALUES
('sahil_misafir',       @demo_hash, 'misafir',    1,    NULL),
('nur_misafir',         @demo_hash, 'misafir',    2,    NULL),
('furkan_misafir',      @demo_hash, 'misafir',    3,    NULL),
('sefa_resepsiyon',     @demo_hash, 'resepsiyon', NULL, 1),
('hayrunnisa_yonetici', @demo_hash, 'yonetici',   NULL, 2);

-- 8. Rezervasyon (durum: 'beklemede','onaylandi','konaklamada','tamamlandi','iptal')
--    #1 'onaylandi' girilir; check-in trigger'i 'konaklamada' yapar.
--    #4 iptal oldugu icin #2 ile ayni odada/tarihte olsa da cakisma sayilmaz.
INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum) VALUES
(1, 2, '2026-12-17', '2026-12-21', 2, 'onaylandi'),
(2, 3, '2026-12-20', '2026-12-23', 3, 'onaylandi'),
(3, 1, '2026-11-10', '2026-11-12', 1, 'tamamlandi'),
(3, 3, '2026-12-21', '2026-12-22', 2, 'iptal'),
(1, 1, '2026-12-28', '2026-12-31', 2, 'beklemede');

-- 9. Konaklama (uq_konaklama_rezervasyon, ck_konaklama_durum, personel_id zorunlu)
INSERT INTO Konaklama (rezervasyon_id, personel_id, checkin_zamani, checkout_zamani, durum) VALUES
(1, 1, '2026-12-17 14:10:00', NULL,                  'devam'),
(3, 1, '2026-11-10 14:05:00', '2026-11-12 11:30:00', 'tamamlandi');

-- Trigger'lar yuklu degilse de durumlar tutarli kalsin (trigger varsa zararsiz)
UPDATE Oda         SET durum = 'dolu'        WHERE oda_id = 2;
UPDATE Rezervasyon SET durum = 'konaklamada' WHERE rezervasyon_id = 1;

-- 10. KonaklamaHizmeti (tarihler konaklama araliginda)
INSERT INTO KonaklamaHizmeti (konaklama_id, hizmet_id, adet, tarih) VALUES
(1, 1, 2, '2026-12-18'),
(1, 2, 1, '2026-12-17'),
(2, 3, 1, '2026-11-11');

-- 11. Odeme (yontem: 'nakit','kart','havale')
--     Konaklama #2: 2 gece x 2050 + SPA 1500 = 5600 (tam odenmis)
--     Konaklama #1: 4 gece x 2800 + hizmetler = kismi odeme
INSERT INTO Odeme (konaklama_id, tutar, yontem, tarih) VALUES
(1, 4000.00, 'kart',  '2026-12-17 14:15:00'),
(2, 5600.00, 'nakit', '2026-11-12 11:25:00');

-- 12. TemizlikKaydi (durum: 'bekliyor','tamamlandi')
INSERT INTO TemizlikKaydi (oda_id, personel_id, temizlik_zamani, notlar, durum) VALUES
(4, 3, '2026-12-14 10:30:00', 'Standart temizlik ve havlu degisimi', 'tamamlandi'),
(1, 3, '2026-11-12 12:15:00', 'Cikis sonrasi oda hazirligi',         'tamamlandi'),
(4, 3, '2026-12-19 18:00:00', 'Misafir cikisi sonrasi temizlik sirada', 'bekliyor');

-- 202'nin yeni temizligi bekliyor; temizlik trigger'i eklense de durum dogru kalsin
UPDATE Oda SET durum = 'temizlikte' WHERE oda_id = 4;


-- ============================================================================
-- SONUC GORUNTULEME: yuklenen verinin ozeti (her sorgu ayri sonuc tablosu)
-- ============================================================================

SELECT '1) MISAFIRLER' AS bolum;
SELECT misafir_id,
       CONCAT(ad, ' ', soyad) AS ad_soyad,
       tc_pasaport, telefon, email, dogum_tarihi
FROM Misafir
ORDER BY misafir_id;

SELECT '2) PERSONEL' AS bolum;
SELECT personel_id,
       CONCAT(ad, ' ', soyad) AS ad_soyad,
       gorev, telefon, ise_giris_tarihi
FROM Personel
ORDER BY personel_id;

SELECT '3) ODA TIPLERI' AS bolum;
SELECT oda_tipi_id, ad, kapasite, temel_fiyat, aciklama
FROM OdaTipi
ORDER BY oda_tipi_id;

SELECT '4) ODALAR' AS bolum;
SELECT o.oda_id, o.oda_no, o.kat, t.ad AS oda_tipi, o.durum
FROM Oda o
INNER JOIN OdaTipi t ON t.oda_tipi_id = o.oda_tipi_id
ORDER BY o.oda_no;

SELECT '5) SEZON FIYATLARI' AS bolum;
SELECT s.sezon_id, t.ad AS oda_tipi, s.sezon_adi, s.baslangic, s.bitis, s.gecelik_fiyat
FROM SezonFiyati s
INNER JOIN OdaTipi t ON t.oda_tipi_id = s.oda_tipi_id
ORDER BY t.ad, s.baslangic;

SELECT '6) EK HIZMETLER' AS bolum;
SELECT hizmet_id, ad, birim_fiyat
FROM EkHizmet
ORDER BY hizmet_id;

SELECT '7) KULLANICILAR' AS bolum;
SELECT k.kullanici_id, k.kullanici_adi, k.rol,
       COALESCE(CONCAT(m.ad, ' ', m.soyad), CONCAT(p.ad, ' ', p.soyad)) AS kisi
FROM Kullanici k
LEFT JOIN Misafir m ON m.misafir_id  = k.misafir_id
LEFT JOIN Personel p ON p.personel_id = k.personel_id
ORDER BY k.kullanici_id;

SELECT '8) REZERVASYONLAR' AS bolum;
SELECT r.rezervasyon_id,
       CONCAT(m.ad, ' ', m.soyad) AS misafir,
       o.oda_no, r.giris_tarihi, r.cikis_tarihi,
       DATEDIFF(r.cikis_tarihi, r.giris_tarihi) AS gece,
       r.kisi_sayisi, r.durum
FROM Rezervasyon r
INNER JOIN Misafir m ON m.misafir_id = r.misafir_id
INNER JOIN Oda o     ON o.oda_id     = r.oda_id
ORDER BY r.rezervasyon_id;

SELECT '9) KONAKLAMALAR' AS bolum;
SELECT k.konaklama_id, k.rezervasyon_id,
       CONCAT(m.ad, ' ', m.soyad) AS misafir,
       o.oda_no,
       CONCAT(p.ad, ' ', p.soyad) AS check_in_yapan,
       k.checkin_zamani, k.checkout_zamani, k.durum
FROM Konaklama k
INNER JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
INNER JOIN Misafir m     ON m.misafir_id     = r.misafir_id
INNER JOIN Oda o         ON o.oda_id         = r.oda_id
INNER JOIN Personel p    ON p.personel_id    = k.personel_id
ORDER BY k.konaklama_id;

SELECT '10) KONAKLAMA EK HIZMETLERI' AS bolum;
SELECT kh.id, kh.konaklama_id,
       CONCAT(m.ad, ' ', m.soyad) AS misafir,
       e.ad AS hizmet, kh.adet, e.birim_fiyat,
       kh.adet * e.birim_fiyat AS tutar, kh.tarih
FROM KonaklamaHizmeti kh
INNER JOIN EkHizmet e    ON e.hizmet_id      = kh.hizmet_id
INNER JOIN Konaklama k   ON k.konaklama_id   = kh.konaklama_id
INNER JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
INNER JOIN Misafir m     ON m.misafir_id     = r.misafir_id
ORDER BY kh.id;

SELECT '11) ODEMELER' AS bolum;
SELECT od.odeme_id, od.konaklama_id,
       CONCAT(m.ad, ' ', m.soyad) AS misafir,
       od.tutar, od.yontem, od.tarih
FROM Odeme od
INNER JOIN Konaklama k   ON k.konaklama_id   = od.konaklama_id
INNER JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
INNER JOIN Misafir m     ON m.misafir_id     = r.misafir_id
ORDER BY od.odeme_id;

SELECT '12) KONAKLAMA FINANS OZETI' AS bolum;
SELECT k.konaklama_id,
       CONCAT(m.ad, ' ', m.soyad) AS misafir,
       o.oda_no,
       DATEDIFF(r.cikis_tarihi, r.giris_tarihi) AS gece,
       COALESCE((SELECT SUM(kh.adet * e.birim_fiyat)
                 FROM KonaklamaHizmeti kh
                 INNER JOIN EkHizmet e ON e.hizmet_id = kh.hizmet_id
                 WHERE kh.konaklama_id = k.konaklama_id), 0) AS ek_hizmet_tutari,
       COALESCE((SELECT SUM(od.tutar)
                 FROM Odeme od
                 WHERE od.konaklama_id = k.konaklama_id), 0) AS odenen_toplam
FROM Konaklama k
INNER JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
INNER JOIN Misafir m     ON m.misafir_id     = r.misafir_id
INNER JOIN Oda o         ON o.oda_id         = r.oda_id
ORDER BY k.konaklama_id;

SELECT '13) TEMIZLIK KAYITLARI' AS bolum;
SELECT t.temizlik_id, o.oda_no,
       CONCAT(p.ad, ' ', p.soyad) AS personel,
       t.temizlik_zamani, t.durum, t.notlar
FROM TemizlikKaydi t
INNER JOIN Oda o      ON o.oda_id      = t.oda_id
INNER JOIN Personel p ON p.personel_id = t.personel_id
ORDER BY t.temizlik_id;

SELECT '14) ISLEM LOG (TRIGGER KAYITLARI)' AS bolum;
SELECT log_id, tablo_adi, kayit_id, islem, islem_zamani
FROM IslemLog
ORDER BY log_id;

SELECT '15) TABLO SATIR SAYILARI' AS bolum;
SELECT 'OdaTipi' AS tablo, COUNT(*) AS satir FROM OdaTipi
UNION ALL SELECT 'EkHizmet',         COUNT(*) FROM EkHizmet
UNION ALL SELECT 'Misafir',          COUNT(*) FROM Misafir
UNION ALL SELECT 'Personel',         COUNT(*) FROM Personel
UNION ALL SELECT 'Oda',              COUNT(*) FROM Oda
UNION ALL SELECT 'SezonFiyati',      COUNT(*) FROM SezonFiyati
UNION ALL SELECT 'Kullanici',        COUNT(*) FROM Kullanici
UNION ALL SELECT 'Rezervasyon',      COUNT(*) FROM Rezervasyon
UNION ALL SELECT 'Konaklama',        COUNT(*) FROM Konaklama
UNION ALL SELECT 'KonaklamaHizmeti', COUNT(*) FROM KonaklamaHizmeti
UNION ALL SELECT 'Odeme',            COUNT(*) FROM Odeme
UNION ALL SELECT 'TemizlikKaydi',    COUNT(*) FROM TemizlikKaydi
UNION ALL SELECT 'IslemLog',         COUNT(*) FROM IslemLog;

SELECT '16) KONAKLAMA HESAPLARI' AS bolum;
CALL sp_konaklama_toplam_tutar(1);
CALL sp_konaklama_toplam_tutar(2);

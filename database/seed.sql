USE otel_rezervasyon;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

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

-- 1. OdaTipi
INSERT INTO OdaTipi (ad, kapasite, aciklama) VALUES
('Standart', 2, 'Cift kisilik veya iki tek kisilik yatakli standart oda'),
('Aile', 4, 'Genis aile odasi'),
('Suit', 3, 'Oturma alanli suit oda');

-- 2. EkHizmet
INSERT INTO EkHizmet (ad, birim_fiyat) VALUES
('Kahvalti', 450.00),
('Havalimani Transfer', 900.00),
('SPA', 1500.00),
('Camasir Yikama', 350.00);

-- 3. Misafir
INSERT INTO Misafir (ad, soyad, tc_pasaport, telefon, email) VALUES
('Sahil Deniz', 'Sezgin', '12345678901', '+905055550101', 'sahil.sezgin@example.com'),
('Nur', 'Karadag', '23456789012', '+905065550102', 'nur.karadag@example.com'),
('Furkan Can', 'Ozdemir', '34567890123', '+905075550103', 'furkan.ozdemir@example.com');

-- 4. Personel
INSERT INTO Personel (ad, soyad, gorev, telefon) VALUES
('Sefa', 'Demir', 'resepsiyon', '+905325550201'),
('Hayrunnisa', 'Sancar', 'yonetici', '+905335550202'),
('Beyza', 'Balpetek', 'kat_hizmetleri', '+905345550203');

-- 5. Oda (durum: 'musait','dolu','temizlikte','bakimda')
INSERT INTO Oda (oda_no, kat, oda_tipi_id, durum) VALUES
('101', 1, 1, 'musait'),
('102', 1, 1, 'dolu'),
('201', 2, 2, 'musait'),
('202', 2, 3, 'temizlikte');

-- 6. SezonFiyati (baslangic ve bitis dahil)
INSERT INTO SezonFiyati (oda_tipi_id, sezon_adi, baslangic, bitis, gecelik_fiyat) VALUES
(1, 'Kis Sezonu', '2026-12-01', '2027-02-28', 2800.00),
(1, 'Yaz Sezonu', '2026-06-01', '2026-08-31', 4200.00),
(2, 'Kis Sezonu', '2026-12-01', '2027-02-28', 4600.00),
(3, 'Kis Sezonu', '2026-12-01', '2027-02-28', 5400.00);

-- 7. Kullanici (ck_kullanici_rol_baglanti uyumlu)
INSERT INTO Kullanici (kullanici_adi, sifre_hash, rol, misafir_id, personel_id) VALUES
('sahil_misafir', 'hash_demo_1', 'misafir', 1, NULL),
('nur_misafir', 'hash_demo_2', 'misafir', 2, NULL),
('furkan_misafir', 'hash_demo_5', 'misafir', 3, NULL),
('sefa_resepsiyon', 'hash_demo_3', 'resepsiyon', NULL, 1),
('hayrunnisa_yonetici', 'hash_demo_4', 'yonetici', NULL, 2);

-- 8. Rezervasyon (durum: 'onaylandi','konaklamada','tamamlandi','iptal')
INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, durum) VALUES
(1, 2, '2026-12-14', '2026-12-17', 'konaklamada'),
(2, 3, '2026-12-20', '2026-12-23', 'onaylandi'),
(3, 1, '2026-11-10', '2026-11-12', 'tamamlandi');

-- 9. Konaklama (uq_konaklama_rezervasyon & ck_konaklama_durum uyumlu)
INSERT INTO Konaklama (rezervasyon_id, checkin_zamani, checkout_zamani, durum) VALUES
(1, '2026-12-14 14:10:00', NULL, 'devam'),
(3, '2026-11-10 14:05:00', '2026-11-12 11:30:00', 'tamamlandi');

-- 10. KonaklamaHizmeti
INSERT INTO KonaklamaHizmeti (konaklama_id, hizmet_id, adet, tarih) VALUES
(1, 1, 2, '2026-12-15'),
(1, 2, 1, '2026-12-14'),
(2, 3, 1, '2026-11-11');

-- 11. Odeme (yontem: 'nakit','kredi_karti','havale')
INSERT INTO Odeme (konaklama_id, tutar, yontem, tarih) VALUES
(1, 4000.00, 'kredi_karti', '2026-12-14 14:15:00'),
(2, 5600.00, 'nakit', '2026-11-12 11:25:00');

-- 12. TemizlikKaydi
INSERT INTO TemizlikKaydi (oda_id, personel_id, temizlik_zamani, notlar) VALUES
(4, 3, '2026-12-14 10:30:00', 'Standart temizlik ve havlu degisimi'),
(1, 3, '2026-11-12 12:15:00', 'Cikis sonrasi oda hazirligi');

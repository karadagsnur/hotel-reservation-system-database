-- örnek veri

USE otel_rezervasyon;
SET NAMES utf8mb4;

-- 1. Oda: 15 yeni oda (oda_id 6-20)
INSERT INTO Oda (oda_no, kat, oda_tipi_id, durum) VALUES
('103', 1, 1, 'musait'), ('104', 1, 1, 'musait'), ('105', 1, 1, 'musait'),
('106', 1, 1, 'musait'), ('203', 2, 2, 'musait'), ('204', 2, 2, 'musait'),
('205', 2, 2, 'musait'), ('206', 2, 1, 'musait'), ('302', 3, 3, 'musait'),
('303', 3, 3, 'musait'), ('304', 3, 2, 'musait'), ('305', 3, 1, 'musait'),
('401', 4, 3, 'musait'), ('402', 4, 3, 'musait'), ('403', 4, 2, 'musait');

-- 2. Misafir: 47 yeni misafir (misafir_id 4-50)
INSERT INTO Misafir (ad, soyad, tc_pasaport, telefon, email, dogum_tarihi)
WITH RECURSIVE s (n) AS (
    SELECT 4 UNION ALL SELECT n + 1 FROM s WHERE n < 50
)
SELECT ELT(1 + n % 10, 'Ahmet','Elif','Mehmet','Zeynep','Can','Ayse','Burak','Merve','Emre','Selin'),
       ELT(1 + n % 7, 'Yilmaz','Kaya','Celik','Sahin','Aydin','Arslan','Dogan'),
       CONCAT('400000000', LPAD(n, 2, '0')),
       CONCAT('+9050000000', LPAD(n, 2, '0')),
       CONCAT('misafir', n, '@example.com'),
       DATE_ADD('1970-01-15', INTERVAL n * 200 DAY)
  FROM s;

-- 3. Rezervasyon: 15 oda x 14 hafta = 210 kayit
--    Her odanin haftada bir rezervasyonu olur, bu yuzden cakisma olusmaz.
DROP TEMPORARY TABLE IF EXISTS tmp_rez;
CREATE TEMPORARY TABLE tmp_rez AS
WITH RECURSIVE
odalar (o) AS (SELECT 6 UNION ALL SELECT o + 1 FROM odalar WHERE o < 20),
haftalar (h) AS (SELECT 0 UNION ALL SELECT h + 1 FROM haftalar WHERE h < 13)
SELECT o AS oda_id, h,
       1 + (o * 7 + h * 11) % 50 AS misafir_id,
       1 + (o + h) % 2           AS kisi_sayisi,
       CURDATE() + INTERVAL (h * 7 - 70 + o % 4) DAY AS giris,
       IF(h = 9 AND o % 2 = 0, 7, 2 + (o + h) % 3)   AS gece
  FROM odalar CROSS JOIN haftalar;

INSERT INTO Rezervasyon
       (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_zamani)
SELECT misafir_id, oda_id, giris, giris + INTERVAL gece DAY, kisi_sayisi,
       CASE
           WHEN h <> 9 AND (oda_id + h * 3) % 12 = 0   THEN 'iptal'
           WHEN giris + INTERVAL gece DAY < CURDATE()  THEN 'tamamlandi'
           WHEN giris > CURDATE() AND (oda_id + h) % 5 = 0 THEN 'beklemede'
           ELSE 'onaylandi'
       END,
       LEAST(giris - INTERVAL 10 DAY, CURDATE())
  FROM tmp_rez
 ORDER BY giris, oda_id;

-- 4. Konaklama: gecmis rezervasyonlar tamamlanmis, bugun otelde olanlar 'devam'
--    (Trigger Rezervasyon'u guncelledigi icin liste once gecici tabloya alinir.)
DROP TEMPORARY TABLE IF EXISTS tmp_kon;
CREATE TEMPORARY TABLE tmp_kon AS
SELECT rezervasyon_id, giris_tarihi, cikis_tarihi, durum
  FROM Rezervasyon
 WHERE oda_id BETWEEN 6 AND 20
   AND (durum = 'tamamlandi' OR (durum = 'onaylandi' AND giris_tarihi < CURDATE()));

INSERT INTO Konaklama (rezervasyon_id, personel_id, checkin_zamani, checkout_zamani, durum)
SELECT rezervasyon_id, 1,
       TIMESTAMP(giris_tarihi, '14:00:00'),
       IF(durum = 'tamamlandi', TIMESTAMP(cikis_tarihi, '11:00:00'), NULL),
       IF(durum = 'tamamlandi', 'tamamlandi', 'devam')
  FROM tmp_kon
 ORDER BY giris_tarihi, rezervasyon_id;

-- 5. KonaklamaHizmeti: herkese kahvalti, her ucuncu konaklamaya bir ek hizmet
INSERT INTO KonaklamaHizmeti (konaklama_id, hizmet_id, adet, tarih)
SELECT k.konaklama_id, 1, r.kisi_sayisi, r.giris_tarihi + INTERVAL 1 DAY
  FROM Konaklama k JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
 WHERE r.oda_id BETWEEN 6 AND 20
UNION ALL
SELECT k.konaklama_id, 2 + k.konaklama_id % 3, 1, r.giris_tarihi + INTERVAL 1 DAY
  FROM Konaklama k JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
 WHERE r.oda_id BETWEEN 6 AND 20 AND k.konaklama_id % 3 = 0;

-- 6. Odeme: cikis yapanlar toplam tutarin tamamini odemis
--    (her gecenin sezon fiyati, sezon yoksa temel fiyat + ek hizmetler)
INSERT INTO Odeme (konaklama_id, tutar, yontem, tarih)
WITH RECURSIVE g (n) AS (SELECT 0 UNION ALL SELECT n + 1 FROM g WHERE n < 6),
oda_ucreti AS (
    SELECT k.konaklama_id, k.checkout_zamani,
           SUM(COALESCE(sf.gecelik_fiyat, ot.temel_fiyat)) AS tutar
      FROM Konaklama k
      JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
      JOIN Oda o         ON o.oda_id = r.oda_id
      JOIN OdaTipi ot    ON ot.oda_tipi_id = o.oda_tipi_id
      JOIN g             ON r.giris_tarihi + INTERVAL g.n DAY < r.cikis_tarihi
      LEFT JOIN SezonFiyati sf
             ON sf.oda_tipi_id = o.oda_tipi_id
            AND r.giris_tarihi + INTERVAL g.n DAY BETWEEN sf.baslangic AND sf.bitis
     WHERE k.durum = 'tamamlandi' AND r.oda_id BETWEEN 6 AND 20
     GROUP BY k.konaklama_id, k.checkout_zamani
)
SELECT u.konaklama_id,
       u.tutar + (SELECT COALESCE(SUM(kh.adet * e.birim_fiyat), 0)
                    FROM KonaklamaHizmeti kh
                    JOIN EkHizmet e ON e.hizmet_id = kh.hizmet_id
                   WHERE kh.konaklama_id = u.konaklama_id),
       ELT(1 + u.konaklama_id % 3, 'nakit', 'kart', 'havale'),
       u.checkout_zamani
  FROM oda_ucreti u;

-- 7. TemizlikKaydi: her cikistan sonra oda temizlenmis
INSERT INTO TemizlikKaydi (oda_id, personel_id, temizlik_zamani, notlar, durum)
SELECT r.oda_id, 3, TIMESTAMP(r.cikis_tarihi, '13:00:00'), 'Cikis sonrasi temizlik', 'tamamlandi'
  FROM Konaklama k JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
 WHERE k.durum = 'tamamlandi' AND r.oda_id BETWEEN 6 AND 20;

DROP TEMPORARY TABLE tmp_rez;
DROP TEMPORARY TABLE tmp_kon;

-- Kontrol: 20 / 50 / 215 olmali
SELECT (SELECT COUNT(*) FROM Oda)         AS oda,
       (SELECT COUNT(*) FROM Misafir)     AS misafir,
       (SELECT COUNT(*) FROM Rezervasyon) AS rezervasyon;
SELECT durum, COUNT(*) AS adet FROM Rezervasyon GROUP BY durum;

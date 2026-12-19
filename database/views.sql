-- view'lar: bugunku giris/cikislar ve oda durumu
USE otel_rezervasyon;
SET NAMES utf8mb4;

-- 1) Bugun giris ve cikis yapacak misafirler
CREATE OR REPLACE VIEW vw_bugun_giris_cikis AS
SELECT 'giris' AS islem, r.rezervasyon_id, m.ad, m.soyad, m.telefon, o.oda_no,
       r.giris_tarihi, r.cikis_tarihi
  FROM Rezervasyon r
  JOIN Misafir m ON m.misafir_id = r.misafir_id
  JOIN Oda o     ON o.oda_id = r.oda_id
 WHERE r.giris_tarihi = CURDATE() AND r.durum = 'onaylandi'
UNION ALL
SELECT 'cikis', r.rezervasyon_id, m.ad, m.soyad, m.telefon, o.oda_no,
       r.giris_tarihi, r.cikis_tarihi
  FROM Rezervasyon r
  JOIN Misafir m ON m.misafir_id = r.misafir_id
  JOIN Oda o     ON o.oda_id = r.oda_id
 WHERE r.cikis_tarihi = CURDATE() AND r.durum = 'konaklamada';

-- 2) Oda bazinda guncel durum ve son temizlik tarihi
CREATE OR REPLACE VIEW vw_oda_durum AS
SELECT o.oda_id, o.oda_no, o.kat, ot.ad AS oda_tipi, o.durum,
       (SELECT MAX(t.temizlik_zamani)
          FROM TemizlikKaydi t
         WHERE t.oda_id = o.oda_id AND t.durum = 'tamamlandi') AS son_temizlik
  FROM Oda o
  JOIN OdaTipi ot ON ot.oda_tipi_id = o.oda_tipi_id;

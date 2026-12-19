--aylık rapor proseduru
USE otel_rezervasyon;
SET NAMES utf8mb4;

DELIMITER $$

DROP PROCEDURE IF EXISTS sp_aylik_rapor$$

CREATE PROCEDURE sp_aylik_rapor(
    IN p_yil INT,
    IN p_ay INT
)
BEGIN
    DECLARE v_ay_bas DATE;
    DECLARE v_ay_son DATE;

    DECLARE v_gun INT DEFAULT 0;
    DECLARE v_oda INT DEFAULT 0;
    DECLARE v_toplam INT DEFAULT 0;
    DECLARE v_dolu INT DEFAULT 0;

    DECLARE v_gelir DECIMAL(12,2) DEFAULT 0;

    -- 1. Yil ve ay kontrolleri
    IF p_yil IS NULL OR p_ay IS NULL
       OR p_yil NOT BETWEEN 2000 AND 2100
       OR p_ay NOT BETWEEN 1 AND 12 THEN

        SIGNAL SQLSTATE '45001'
            SET MESSAGE_TEXT = 'Gecersiz yil veya ay';

    END IF;

    -- 2. Ayin baslangic ve bitis tarihlerini hesapla
    SET v_ay_bas = STR_TO_DATE(
        CONCAT(p_yil, '-', LPAD(p_ay, 2, '0'), '-01'),
        '%Y-%m-%d'
    );

    SET v_ay_son = DATE_ADD(v_ay_bas, INTERVAL 1 MONTH);

    -- 3. Ayin toplam gun sayisi
    SET v_gun = DATEDIFF(v_ay_son, v_ay_bas);

    -- 4. Bakimda olmayan aktif odalari say
    SELECT COUNT(*)
      INTO v_oda
      FROM Oda
     WHERE durum IS NOT NULL
       AND durum <> 'bakimda';

    -- 5. Toplam oda-gece kapasitesi
    SET v_toplam = v_gun * v_oda;

    -- 6. Dolu oda gecelerini hesapla
    -- Her oda ve her gece yalnizca bir kez sayilir.
    WITH RECURSIVE gunler (gece) AS (
        SELECT v_ay_bas

        UNION ALL

        SELECT gece + INTERVAL 1 DAY
          FROM gunler
         WHERE gece + INTERVAL 1 DAY < v_ay_son
    )

    SELECT COUNT(*)
      INTO v_dolu
      FROM (
          SELECT DISTINCT
                 r.oda_id,
                 g.gece
            FROM Rezervasyon r
            JOIN gunler g
              ON g.gece >= r.giris_tarihi
             AND g.gece < r.cikis_tarihi
            JOIN Oda o
              ON o.oda_id = r.oda_id
           WHERE r.durum IN (
               'onaylandi',
               'konaklamada',
               'tamamlandi'
           )
             AND o.durum IS NOT NULL
             AND o.durum <> 'bakimda'
      ) AS dolu_geceler;

    -- 7. Ay icinde alinan toplam odemeler
    SELECT COALESCE(SUM(tutar), 0)
      INTO v_gelir
      FROM Odeme
     WHERE tarih >= v_ay_bas
       AND tarih < v_ay_son;

    -- 8. Aylik rapor sonucunu goster
    SELECT
        p_yil AS yil,
        p_ay AS ay,
        v_gun AS gun_sayisi,
        v_oda AS oda_sayisi,
        v_toplam AS toplam_oda_gecesi,
        v_dolu AS dolu_oda_gecesi,

        IF(
            v_toplam = 0,
            0,
            ROUND((v_dolu * 100.0) / v_toplam, 2)
        ) AS doluluk_yuzdesi,

        v_gelir AS gelir;

END$$

DELIMITER ;

-- Prosedurun olusturuldugunu kontrol et
SELECT ROUTINE_NAME AS prosedur
FROM information_schema.ROUTINES
WHERE ROUTINE_SCHEMA = DATABASE()
  AND ROUTINE_TYPE = 'PROCEDURE'
  AND ROUTINE_NAME = 'sp_aylik_rapor';

-- konaklama toplam tutar  
USE otel_rezervasyon;

SET NAMES utf8mb4;
DELIMITER $$

DROP PROCEDURE IF EXISTS sp_konaklama_toplam_tutar$$

CREATE PROCEDURE sp_konaklama_toplam_tutar(
    IN p_konaklama_id INT UNSIGNED
)
BEGIN
    DECLARE v_giris DATE DEFAULT NULL;
    DECLARE v_cikis DATE DEFAULT NULL;
    DECLARE v_tip INT UNSIGNED DEFAULT NULL;
    DECLARE v_temel DECIMAL(10,2) DEFAULT 0;
    DECLARE v_oda_tutari DECIMAL(12,2) DEFAULT 0;
    DECLARE v_hizmet DECIMAL(12,2) DEFAULT 0;
    DECLARE v_odenen DECIMAL(12,2) DEFAULT 0;

    -- Konaklama bilgilerini getir
    SELECT r.giris_tarihi,
           r.cikis_tarihi,
           o.oda_tipi_id,
           ot.temel_fiyat
      INTO v_giris, v_cikis, v_tip, v_temel
      FROM Konaklama k
      JOIN Rezervasyon r
        ON r.rezervasyon_id = k.rezervasyon_id
      JOIN Oda o
        ON o.oda_id = r.oda_id
      JOIN OdaTipi ot
        ON ot.oda_tipi_id = o.oda_tipi_id
     WHERE k.konaklama_id = p_konaklama_id;

    -- Konaklama ve tarih kontrolü
    IF v_giris IS NULL
       OR v_cikis IS NULL
       OR v_cikis <= v_giris THEN

        SIGNAL SQLSTATE '45002'
            SET MESSAGE_TEXT = 'Konaklama veya tarih bilgisi gecersiz';
    END IF;

    -- Her gece için fiyat hesapla
    -- Sezon fiyatı yoksa temel fiyatı kullan
    WITH RECURSIVE geceler (gece) AS (
        SELECT v_giris

        UNION ALL

        SELECT gece + INTERVAL 1 DAY
          FROM geceler
         WHERE gece + INTERVAL 1 DAY < v_cikis
    )

    SELECT COALESCE(
               SUM(
                   COALESCE(
                       (
                           SELECT sf.gecelik_fiyat
                             FROM SezonFiyati sf
                            WHERE sf.oda_tipi_id = v_tip
                              AND g.gece BETWEEN sf.baslangic
                                             AND sf.bitis
                            ORDER BY sf.baslangic DESC
                            LIMIT 1
                       ),
                       v_temel
                   )
               ),
               0
           )
      INTO v_oda_tutari
      FROM geceler g;

    -- Ek hizmet ücretlerini hesapla
    SELECT COALESCE(SUM(kh.adet * eh.birim_fiyat), 0)
      INTO v_hizmet
      FROM KonaklamaHizmeti kh
      JOIN EkHizmet eh ON eh.hizmet_id = kh.hizmet_id
     WHERE kh.konaklama_id = p_konaklama_id;

    -- Ödenen toplam tutarı hesapla
    SELECT COALESCE(SUM(tutar), 0)
      INTO v_odenen
      FROM Odeme
     WHERE konaklama_id = p_konaklama_id;

    -- Sonuçları göster
    SELECT DATEDIFF(v_cikis, v_giris) AS gece_sayisi,
           v_oda_tutari AS oda_tutari,
           v_hizmet AS hizmet_tutari,
           v_oda_tutari + v_hizmet AS toplam,
           v_odenen AS odenen,
           v_oda_tutari + v_hizmet - v_odenen AS kalan;

END$$

DELIMITER ;

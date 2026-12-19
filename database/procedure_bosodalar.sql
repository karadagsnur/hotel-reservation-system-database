-- bos odalar prosedur
USE otel_rezervasyon;

SET NAMES utf8mb4;
DELIMITER $$

DROP PROCEDURE IF EXISTS sp_bos_odalar$$
CREATE PROCEDURE sp_bos_odalar(
    IN p_giris        DATE,
    IN p_cikis        DATE,
    IN p_oda_tipi_id  INT UNSIGNED
)
BEGIN
    IF p_giris IS NULL OR p_cikis IS NULL THEN
        SIGNAL SQLSTATE '45001'
            SET MESSAGE_TEXT = 'Giris ve cikis tarihi zorunludur';
    END IF;

    IF p_cikis <= p_giris THEN
        SIGNAL SQLSTATE '45001'
            SET MESSAGE_TEXT = 'Cikis tarihi giris tarihinden sonra olmalidir';
    END IF;

    SELECT o.oda_id,
           o.oda_no,
           o.kat,
           ot.oda_tipi_id,
           ot.ad          AS oda_tipi,
           ot.kapasite,
           ot.temel_fiyat
      FROM Oda o
      JOIN OdaTipi ot ON ot.oda_tipi_id = o.oda_tipi_id
     WHERE o.durum <> 'bakimda'
       AND (p_oda_tipi_id IS NULL OR o.oda_tipi_id = p_oda_tipi_id)
       AND NOT EXISTS (
            SELECT 1
              FROM Rezervasyon r
             WHERE r.oda_id = o.oda_id
               AND r.durum <> 'iptal'
               AND p_giris < r.cikis_tarihi
               AND p_cikis > r.giris_tarihi
       )
               AND NOT EXISTS (
            SELECT 1
              FROM Konaklama k
              JOIN Rezervasyon r2 ON r2.rezervasyon_id = k.rezervasyon_id
             WHERE r2.oda_id = o.oda_id
               AND k.durum = 'devam'
               AND r2.cikis_tarihi < CURDATE()
               AND p_giris <= CURDATE()
       )
     ORDER BY o.oda_no;
END$$

DELIMITER ;

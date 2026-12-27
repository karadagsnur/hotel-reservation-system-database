USE otel_rezervasyon;
SET NAMES utf8mb4;
DELIMITER $$

DROP PROCEDURE IF EXISTS sp_checkout$$
CREATE PROCEDURE sp_checkout(
    IN p_konaklama_id  INT UNSIGNED,
    IN p_odeme_tutari  DECIMAL(10,2),
    IN p_yontem        VARCHAR(20)
)
BEGIN
    DECLARE v_durum  VARCHAR(20) DEFAULT NULL;
    DECLARE v_giris  DATE;
    DECLARE v_cikis  DATE;
    DECLARE v_tip    INT UNSIGNED;
    DECLARE v_temel  DECIMAL(10,2);
    DECLARE v_oda_tutari DECIMAL(12,2) DEFAULT 0;
    DECLARE v_hizmet     DECIMAL(12,2) DEFAULT 0;
    DECLARE v_odenen     DECIMAL(12,2) DEFAULT 0;
    DECLARE v_kalan      DECIMAL(12,2) DEFAULT 0;
    DECLARE v_mesaj      VARCHAR(200);

    -- Herhangi bir adim hata verirse her sey geri alinir
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT durum INTO v_durum
      FROM Konaklama
     WHERE konaklama_id = p_konaklama_id
       FOR UPDATE;

    IF v_durum IS NULL OR v_durum <> 'devam' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Aktif konaklama bulunamadi.';
    END IF;

    -- 1) Konaklamayi kapat (oda ve rezervasyon durumunu trigger gunceller)
    UPDATE Konaklama
       SET durum = 'tamamlandi', checkout_zamani = NOW()
     WHERE konaklama_id = p_konaklama_id;

    -- 2) Son odemeyi kaydet
    IF COALESCE(p_odeme_tutari, 0) <> 0 THEN
        INSERT INTO Odeme (konaklama_id, tutar, yontem)
        VALUES (p_konaklama_id, p_odeme_tutari, p_yontem);
    END IF;

    -- 3) Borc kapandi mi? (sp_konaklama_toplam_tutar ile ayni hesap)
    SELECT r.giris_tarihi, r.cikis_tarihi, o.oda_tipi_id, ot.temel_fiyat
      INTO v_giris, v_cikis, v_tip, v_temel
      FROM Konaklama k
      JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
      JOIN Oda o         ON o.oda_id = r.oda_id
      JOIN OdaTipi ot    ON ot.oda_tipi_id = o.oda_tipi_id
     WHERE k.konaklama_id = p_konaklama_id;

    -- Her gece icin o gecenin sezon fiyati, sezon yoksa temel fiyat
    WITH RECURSIVE geceler (gece) AS (
        SELECT v_giris
        UNION ALL
        SELECT gece + INTERVAL 1 DAY FROM geceler WHERE gece + INTERVAL 1 DAY < v_cikis
    )
    SELECT COALESCE(SUM(COALESCE(
               (SELECT sf.gecelik_fiyat
                  FROM SezonFiyati sf
                 WHERE sf.oda_tipi_id = v_tip
                   AND g.gece BETWEEN sf.baslangic AND sf.bitis
                 ORDER BY sf.baslangic DESC
                 LIMIT 1),
               v_temel)), 0)
      INTO v_oda_tutari
      FROM geceler g;

    SELECT COALESCE(SUM(kh.adet * eh.birim_fiyat), 0)
      INTO v_hizmet
      FROM KonaklamaHizmeti kh
      JOIN EkHizmet eh ON eh.hizmet_id = kh.hizmet_id
     WHERE kh.konaklama_id = p_konaklama_id;

    SELECT COALESCE(SUM(tutar), 0)
      INTO v_odenen
      FROM Odeme
     WHERE konaklama_id = p_konaklama_id;

    SET v_kalan = v_oda_tutari + v_hizmet - v_odenen;

    IF v_kalan > 0 THEN
        SET v_mesaj = CONCAT('Eksik odeme: ', v_kalan, ' TL borc kaldi. Check-out yapilamaz.');
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_mesaj;
    END IF;

    COMMIT;
END$$

DELIMITER ;

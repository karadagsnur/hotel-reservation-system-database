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
    DECLARE v_durum VARCHAR(20) DEFAULT NULL;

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

    -- Oda ve rezervasyon durumunu trigger gunceller
    UPDATE Konaklama
       SET durum = 'tamamlandi', checkout_zamani = NOW()
     WHERE konaklama_id = p_konaklama_id;

    IF COALESCE(p_odeme_tutari, 0) <> 0 THEN
        INSERT INTO Odeme (konaklama_id, tutar, yontem)
        VALUES (p_konaklama_id, p_odeme_tutari, p_yontem);
    END IF;

    COMMIT;
END$$

DELIMITER ;

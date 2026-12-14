-- ============================================================================
-- Dosya: triggers.sql
-- Veritabani: otel_rezervasyon
-- Aciklama: Rezervasyon cakisma kontrolu, oda durum otomasyonu ve IslemLog
-- ============================================================================

USE otel_rezervasyon;

-- Tekrar calistirmalarda "trigger already exists" hatasi almamak icin temizlik
DROP TRIGGER IF EXISTS trg_rezervasyon_cakisma_onle_insert;
DROP TRIGGER IF EXISTS trg_konaklama_checkin_oda_dolu;
DROP TRIGGER IF EXISTS trg_konaklama_checkout_oda_temizlikte;

DROP TRIGGER IF EXISTS trg_rezervasyon_log_insert;
DROP TRIGGER IF EXISTS trg_rezervasyon_log_update;
DROP TRIGGER IF EXISTS trg_rezervasyon_log_delete;

DROP TRIGGER IF EXISTS trg_odeme_log_insert;
DROP TRIGGER IF EXISTS trg_odeme_log_update;
DROP TRIGGER IF EXISTS trg_odeme_log_delete;

DELIMITER $$

-- 1) CAKISAN REZERVASYON ENGELI (BEFORE INSERT)
CREATE TRIGGER trg_rezervasyon_cakisma_onle_insert
BEFORE INSERT ON Rezervasyon
FOR EACH ROW
BEGIN
    IF NEW.durum <> 'iptal' AND EXISTS (
        SELECT 1
        FROM Rezervasyon r
        WHERE r.oda_id = NEW.oda_id
          AND r.durum <> 'iptal'
          AND NEW.giris_tarihi < r.cikis_tarihi
          AND NEW.cikis_tarihi > r.giris_tarihi
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu oda secilen tarih araliginda zaten rezerve edilmis.';
    END IF;
END$$

-- 2) CHECK-IN / CHECK-OUT ODA DURUMU
CREATE TRIGGER trg_konaklama_checkin_oda_dolu
AFTER INSERT ON Konaklama
FOR EACH ROW
BEGIN
    UPDATE Oda o
    INNER JOIN Rezervasyon r ON r.oda_id = o.oda_id
    SET o.durum = 'dolu'
    WHERE r.rezervasyon_id = NEW.rezervasyon_id;
END$$

CREATE TRIGGER trg_konaklama_checkout_oda_temizlikte
AFTER UPDATE ON Konaklama
FOR EACH ROW
BEGIN
    IF NEW.durum = 'tamamlandi' AND (OLD.durum IS NULL OR OLD.durum <> 'tamamlandi') THEN
        UPDATE Oda o
        INNER JOIN Rezervasyon r ON r.oda_id = o.oda_id
        SET o.durum = 'temizlikte'
        WHERE r.rezervasyon_id = NEW.rezervasyon_id;
    END IF;
END$$

-- 3) ISLEM LOG - REZERVASYON
CREATE TRIGGER trg_rezervasyon_log_insert
AFTER INSERT ON Rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, kayit_id, islem, eski_deger, yeni_deger)
    VALUES (
        'Rezervasyon',
        NEW.rezervasyon_id,
        'INSERT',
        NULL,
        JSON_OBJECT(
            'rezervasyon_id', NEW.rezervasyon_id,
            'misafir_id', NEW.misafir_id,
            'oda_id', NEW.oda_id,
            'giris_tarihi', NEW.giris_tarihi,
            'cikis_tarihi', NEW.cikis_tarihi,
            'durum', NEW.durum
        )
    );
END$$

CREATE TRIGGER trg_rezervasyon_log_update
AFTER UPDATE ON Rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, kayit_id, islem, eski_deger, yeni_deger)
    VALUES (
        'Rezervasyon',
        NEW.rezervasyon_id,
        'UPDATE',
        JSON_OBJECT(
            'rezervasyon_id', OLD.rezervasyon_id,
            'misafir_id', OLD.misafir_id,
            'oda_id', OLD.oda_id,
            'giris_tarihi', OLD.giris_tarihi,
            'cikis_tarihi', OLD.cikis_tarihi,
            'durum', OLD.durum
        ),
        JSON_OBJECT(
            'rezervasyon_id', NEW.rezervasyon_id,
            'misafir_id', NEW.misafir_id,
            'oda_id', NEW.oda_id,
            'giris_tarihi', NEW.giris_tarihi,
            'cikis_tarihi', NEW.cikis_tarihi,
            'durum', NEW.durum
        )
    );
END$$

CREATE TRIGGER trg_rezervasyon_log_delete
AFTER DELETE ON Rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, kayit_id, islem, eski_deger, yeni_deger)
    VALUES (
        'Rezervasyon',
        OLD.rezervasyon_id,
        'DELETE',
        JSON_OBJECT(
            'rezervasyon_id', OLD.rezervasyon_id,
            'misafir_id', OLD.misafir_id,
            'oda_id', OLD.oda_id,
            'giris_tarihi', OLD.giris_tarihi,
            'cikis_tarihi', OLD.cikis_tarihi,
            'durum', OLD.durum
        ),
        NULL
    );
END$$

-- 4) ISLEM LOG - ODEME
CREATE TRIGGER trg_odeme_log_insert
AFTER INSERT ON Odeme
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, kayit_id, islem, eski_deger, yeni_deger)
    VALUES (
        'Odeme',
        NEW.odeme_id,
        'INSERT',
        NULL,
        JSON_OBJECT(
            'odeme_id', NEW.odeme_id,
            'konaklama_id', NEW.konaklama_id,
            'tutar', NEW.tutar,
            'yontem', NEW.yontem,
            'tarih', NEW.tarih
        )
    );
END$$

CREATE TRIGGER trg_odeme_log_update
AFTER UPDATE ON Odeme
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, kayit_id, islem, eski_deger, yeni_deger)
    VALUES (
        'Odeme',
        NEW.odeme_id,
        'UPDATE',
        JSON_OBJECT(
            'odeme_id', OLD.odeme_id,
            'konaklama_id', OLD.konaklama_id,
            'tutar', OLD.tutar,
            'yontem', OLD.yontem,
            'tarih', OLD.tarih
        ),
        JSON_OBJECT(
            'odeme_id', NEW.odeme_id,
            'konaklama_id', NEW.konaklama_id,
            'tutar', NEW.tutar,
            'yontem', NEW.yontem,
            'tarih', NEW.tarih
        )
    );
END$$

CREATE TRIGGER trg_odeme_log_delete
AFTER DELETE ON Odeme
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, kayit_id, islem, eski_deger, yeni_deger)
    VALUES (
        'Odeme',
        OLD.odeme_id,
        'DELETE',
        JSON_OBJECT(
            'odeme_id', OLD.odeme_id,
            'konaklama_id', OLD.konaklama_id,
            'tutar', OLD.tutar,
            'yontem', OLD.yontem,
            'tarih', OLD.tarih
        ),
        NULL
    );
END$$

DELIMITER ;

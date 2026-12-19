-- ============================================================================
-- Dosya: triggers.sql
-- Veritabani: otel_rezervasyon
-- Aciklama: Rezervasyon cakisma kontrolu, oda/rezervasyon durum otomasyonu
--           ve IslemLog (denetim kaydi)
--
-- Kurallar:
--   * Tarih araliklari [giris, cikis): giris dahil, cikis haric.
--     Cakisma: yeniGiris < mevcutCikis AND yeniCikis > mevcutGiris
--   * Cakisma kontrolu eszamanli islemlere karsi Oda satiri kilitlenerek
--     (FOR UPDATE) serilestirilir. Tetikleyen tabloyu (Rezervasyon) trigger
--     icinde FOR UPDATE ile okumak MySQL'de 1442 hatasi verir, kullanilmaz.
--   * IslemLog'a yalnizca gercekten degisen UPDATE'ler yazilir.
-- ============================================================================

SET NAMES utf8mb4;
USE otel_rezervasyon;

-- Tekrar calistirmalarda "trigger already exists" hatasi almamak icin temizlik
DROP TRIGGER IF EXISTS trg_rezervasyon_kapasite_insert;
DROP TRIGGER IF EXISTS trg_rezervasyon_kapasite_update;
DROP TRIGGER IF EXISTS trg_sezon_cakisma_insert;
DROP TRIGGER IF EXISTS trg_sezon_cakisma_update;
DROP TRIGGER IF EXISTS trg_temizlik_insert;
DROP TRIGGER IF EXISTS trg_temizlik_update;

DROP TRIGGER IF EXISTS trg_rezervasyon_cakisma_onle_insert;
DROP TRIGGER IF EXISTS trg_rezervasyon_cakisma_onle_update;
DROP TRIGGER IF EXISTS trg_konaklama_checkin_kontrol;
DROP TRIGGER IF EXISTS trg_konaklama_checkin_oda_dolu;
DROP TRIGGER IF EXISTS trg_konaklama_checkout_oda_temizlikte;
DROP TRIGGER IF EXISTS trg_konaklama_silme_oda_geri_al;

DROP TRIGGER IF EXISTS trg_rezervasyon_log_insert;
DROP TRIGGER IF EXISTS trg_rezervasyon_log_update;
DROP TRIGGER IF EXISTS trg_rezervasyon_log_delete;

DROP TRIGGER IF EXISTS trg_odeme_log_insert;
DROP TRIGGER IF EXISTS trg_odeme_log_update;
DROP TRIGGER IF EXISTS trg_odeme_log_delete;

DELIMITER $$

-- ============================================================================
-- 1) CAKISAN REZERVASYON ENGELI
-- ============================================================================

-- 1a) BEFORE INSERT
CREATE TRIGGER trg_rezervasyon_cakisma_onle_insert
BEFORE INSERT ON Rezervasyon
FOR EACH ROW
BEGIN
    DECLARE v_kilit    INT DEFAULT 0;
    DECLARE v_cakisma  INT DEFAULT 0;

    IF NEW.durum <> 'iptal' THEN
        -- Ayni odaya es zamanli iki islemin birbirini gormeden gecmesini
        -- engellemek icin once oda satirini kilitle (islemler sirayla ilerler).
        SELECT COUNT(*) INTO v_kilit
        FROM Oda
        WHERE oda_id = NEW.oda_id
        FOR UPDATE;

    
        SELECT COUNT(*) INTO v_cakisma
        FROM Rezervasyon r
        WHERE r.oda_id = NEW.oda_id
          AND r.durum <> 'iptal'
          AND NEW.giris_tarihi < r.cikis_tarihi
          AND NEW.cikis_tarihi > r.giris_tarihi
          FOR SHARE;

        IF v_cakisma > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Bu oda secilen tarih araliginda zaten rezerve edilmis.';
        END IF;
    END IF;
END$$

-- 1b) BEFORE UPDATE
--     Tarih/oda degisikligi ya da iptalden geri alma ile cakisma olusmasin.
--     Kendi satiri kontrol disi birakilir.
CREATE TRIGGER trg_rezervasyon_cakisma_onle_update
BEFORE UPDATE ON Rezervasyon
FOR EACH ROW
BEGIN
    DECLARE v_kilit    INT DEFAULT 0;
    DECLARE v_cakisma  INT DEFAULT 0;

    IF NEW.durum <> 'iptal'
       AND (   NOT (OLD.oda_id       <=> NEW.oda_id)
            OR NOT (OLD.giris_tarihi <=> NEW.giris_tarihi)
            OR NOT (OLD.cikis_tarihi <=> NEW.cikis_tarihi)
            OR OLD.durum = 'iptal') THEN

        SELECT COUNT(*) INTO v_kilit
        FROM Oda
        WHERE oda_id = NEW.oda_id
        FOR UPDATE;

        SELECT COUNT(*) INTO v_cakisma
        FROM Rezervasyon r
        WHERE r.oda_id = NEW.oda_id
          AND r.rezervasyon_id <> NEW.rezervasyon_id
          AND r.durum <> 'iptal'
          AND NEW.giris_tarihi < r.cikis_tarihi
          AND NEW.cikis_tarihi > r.giris_tarihi
          FOR SHARE;

        IF v_cakisma > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Bu oda secilen tarih araliginda zaten rezerve edilmis.';
        END IF;
    END IF;
END$$


-- ============================================================================
-- 2) CHECK-IN / CHECK-OUT: ODA VE REZERVASYON DURUMU
-- ============================================================================

-- 2a) Check-in oncesi dogrulama
--     Iptal/tamamlanmis/zaten konaklamada olan rezervasyona ya da
--     dolu/bakimdaki odaya check-in yapilamaz.
CREATE TRIGGER trg_konaklama_checkin_kontrol
BEFORE INSERT ON Konaklama
FOR EACH ROW
BEGIN
    DECLARE v_rez_durum  VARCHAR(20);
    DECLARE v_oda_durum  VARCHAR(20);

    IF NEW.durum = 'devam' THEN
        SELECT r.durum, o.durum
          INTO v_rez_durum, v_oda_durum
        FROM Rezervasyon r
        INNER JOIN Oda o ON o.oda_id = r.oda_id
        WHERE r.rezervasyon_id = NEW.rezervasyon_id
        FOR UPDATE;

        IF v_rez_durum IN ('iptal', 'tamamlandi', 'konaklamada') THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Bu rezervasyon icin check-in yapilamaz (durumu uygun degil).';
        END IF;

        IF v_oda_durum IN ('dolu', 'bakimda') THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Oda su anda dolu veya bakimda, check-in yapilamaz.';
        END IF;
    END IF;
END$$

-- 2b) Check-in sonrasi: oda 'dolu', rezervasyon 'konaklamada'
CREATE TRIGGER trg_konaklama_checkin_oda_dolu
AFTER INSERT ON Konaklama
FOR EACH ROW
BEGIN
    IF NEW.durum = 'devam' THEN
        UPDATE Oda o
        INNER JOIN Rezervasyon r ON r.oda_id = o.oda_id
        SET o.durum = 'dolu'
        WHERE r.rezervasyon_id = NEW.rezervasyon_id;

        UPDATE Rezervasyon
        SET durum = 'konaklamada'
        WHERE rezervasyon_id = NEW.rezervasyon_id
          AND durum <> 'iptal';
    END IF;
END$$

-- 2c) Check-out: oda 'temizlikte', rezervasyon 'tamamlandi'
--     Bakimdaki oda 'temizlikte' durumuna cekilmez.
CREATE TRIGGER trg_konaklama_checkout_oda_temizlikte
AFTER UPDATE ON Konaklama
FOR EACH ROW
BEGIN
    IF NEW.durum = 'tamamlandi' AND (OLD.durum IS NULL OR OLD.durum <> 'tamamlandi') THEN
        UPDATE Oda o
        INNER JOIN Rezervasyon r ON r.oda_id = o.oda_id
        SET o.durum = 'temizlikte'
        WHERE r.rezervasyon_id = NEW.rezervasyon_id
          AND o.durum <> 'bakimda';

        UPDATE Rezervasyon
        SET durum = 'tamamlandi'
        WHERE rezervasyon_id = NEW.rezervasyon_id
          AND durum = 'konaklamada';
    END IF;
END$$

-- 2d) Devam eden konaklama silinirse (hatali check-in): durumlari geri al
CREATE TRIGGER trg_konaklama_silme_oda_geri_al
AFTER DELETE ON Konaklama
FOR EACH ROW
BEGIN
    IF OLD.durum = 'devam' THEN
        UPDATE Oda o
        INNER JOIN Rezervasyon r ON r.oda_id = o.oda_id
        SET o.durum = 'musait'
        WHERE r.rezervasyon_id = OLD.rezervasyon_id
          AND o.durum = 'dolu';

        UPDATE Rezervasyon
        SET durum = 'onaylandi'
        WHERE rezervasyon_id = OLD.rezervasyon_id
          AND durum = 'konaklamada';
    END IF;
END$$


-- ============================================================================
-- 3) ISLEM LOG - REZERVASYON
-- ============================================================================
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
            'misafir_id',     NEW.misafir_id,
            'oda_id',         NEW.oda_id,
            'giris_tarihi',   NEW.giris_tarihi,
            'cikis_tarihi',   NEW.cikis_tarihi,
            'kisi_sayisi',    NEW.kisi_sayisi,
            'durum',          NEW.durum
        )
    );
END$$

CREATE TRIGGER trg_rezervasyon_log_update
AFTER UPDATE ON Rezervasyon
FOR EACH ROW
BEGIN
    -- Hicbir alan degismediyse log yazma
    IF NOT (    OLD.misafir_id   <=> NEW.misafir_id
            AND OLD.oda_id       <=> NEW.oda_id
            AND OLD.giris_tarihi <=> NEW.giris_tarihi
            AND OLD.cikis_tarihi <=> NEW.cikis_tarihi
            AND OLD.kisi_sayisi  <=> NEW.kisi_sayisi
            AND OLD.durum        <=> NEW.durum) THEN

        INSERT INTO IslemLog (tablo_adi, kayit_id, islem, eski_deger, yeni_deger)
        VALUES (
            'Rezervasyon',
            NEW.rezervasyon_id,
            'UPDATE',
            JSON_OBJECT(
                'rezervasyon_id', OLD.rezervasyon_id,
                'misafir_id',     OLD.misafir_id,
                'oda_id',         OLD.oda_id,
                'giris_tarihi',   OLD.giris_tarihi,
                'cikis_tarihi',   OLD.cikis_tarihi,
                'kisi_sayisi',    OLD.kisi_sayisi,
                'durum',          OLD.durum
            ),
            JSON_OBJECT(
                'rezervasyon_id', NEW.rezervasyon_id,
                'misafir_id',     NEW.misafir_id,
                'oda_id',         NEW.oda_id,
                'giris_tarihi',   NEW.giris_tarihi,
                'cikis_tarihi',   NEW.cikis_tarihi,
                'kisi_sayisi',    NEW.kisi_sayisi,
                'durum',          NEW.durum
            )
        );
    END IF;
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
            'misafir_id',     OLD.misafir_id,
            'oda_id',         OLD.oda_id,
            'giris_tarihi',   OLD.giris_tarihi,
            'cikis_tarihi',   OLD.cikis_tarihi,
            'kisi_sayisi',    OLD.kisi_sayisi,
            'durum',          OLD.durum
        ),
        NULL
    );
END$$


-- ============================================================================
-- 4) ISLEM LOG - ODEME
-- ============================================================================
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
            'odeme_id',     NEW.odeme_id,
            'konaklama_id', NEW.konaklama_id,
            'tutar',        NEW.tutar,
            'yontem',       NEW.yontem,
            'tarih',        NEW.tarih
        )
    );
END$$

CREATE TRIGGER trg_odeme_log_update
AFTER UPDATE ON Odeme
FOR EACH ROW
BEGIN
    IF NOT (    OLD.konaklama_id <=> NEW.konaklama_id
            AND OLD.tutar        <=> NEW.tutar
            AND OLD.yontem       <=> NEW.yontem
            AND OLD.tarih        <=> NEW.tarih) THEN

        INSERT INTO IslemLog (tablo_adi, kayit_id, islem, eski_deger, yeni_deger)
        VALUES (
            'Odeme',
            NEW.odeme_id,
            'UPDATE',
            JSON_OBJECT(
                'odeme_id',     OLD.odeme_id,
                'konaklama_id', OLD.konaklama_id,
                'tutar',        OLD.tutar,
                'yontem',       OLD.yontem,
                'tarih',        OLD.tarih
            ),
            JSON_OBJECT(
                'odeme_id',     NEW.odeme_id,
                'konaklama_id', NEW.konaklama_id,
                'tutar',        NEW.tutar,
                'yontem',       NEW.yontem,
                'tarih',        NEW.tarih
            )
        );
    END IF;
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
            'odeme_id',     OLD.odeme_id,
            'konaklama_id', OLD.konaklama_id,
            'tutar',        OLD.tutar,
            'yontem',       OLD.yontem,
            'tarih',        OLD.tarih
        ),
        NULL
    );
END$$

-- 5) ODA KAPASITESI KONTROLU
CREATE TRIGGER trg_rezervasyon_kapasite_insert
BEFORE INSERT ON Rezervasyon
FOR EACH ROW
BEGIN
    IF NEW.kisi_sayisi < 1 OR NEW.kisi_sayisi > (
        SELECT ot.kapasite FROM Oda o
        JOIN OdaTipi ot ON ot.oda_tipi_id = o.oda_tipi_id
        WHERE o.oda_id = NEW.oda_id
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Kisi sayisi oda kapasitesine uygun degil.';
    END IF;
END$$

CREATE TRIGGER trg_rezervasyon_kapasite_update
BEFORE UPDATE ON Rezervasyon
FOR EACH ROW
BEGIN
    IF NEW.kisi_sayisi < 1 OR NEW.kisi_sayisi > (
        SELECT ot.kapasite FROM Oda o
        JOIN OdaTipi ot ON ot.oda_tipi_id = o.oda_tipi_id
        WHERE o.oda_id = NEW.oda_id
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Kisi sayisi oda kapasitesine uygun degil.';
    END IF;
END$$

-- 6) TEMIZLIK BITINCE ODA MUSAIT OLUR
CREATE TRIGGER trg_temizlik_insert
AFTER INSERT ON TemizlikKaydi
FOR EACH ROW
BEGIN
    IF NEW.durum = 'tamamlandi' THEN
        UPDATE Oda SET durum = 'musait'
        WHERE oda_id = NEW.oda_id AND durum = 'temizlikte';
    END IF;
END$$

CREATE TRIGGER trg_temizlik_update
AFTER UPDATE ON TemizlikKaydi
FOR EACH ROW
BEGIN
    IF NEW.durum = 'tamamlandi' AND OLD.durum <> 'tamamlandi' THEN
        UPDATE Oda SET durum = 'musait'
        WHERE oda_id = NEW.oda_id AND durum = 'temizlikte';
    END IF;
END$$

-- 7) SEZON TARIHLERI CAKISMASIN (baslangic ve bitis dahil)
CREATE TRIGGER trg_sezon_cakisma_insert
BEFORE INSERT ON SezonFiyati
FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1 FROM SezonFiyati s
        WHERE s.oda_tipi_id = NEW.oda_tipi_id
          AND NEW.baslangic <= s.bitis
          AND NEW.bitis >= s.baslangic
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu oda tipi icin sezon tarihleri cakisiyor.';
    END IF;
END$$

CREATE TRIGGER trg_sezon_cakisma_update
BEFORE UPDATE ON SezonFiyati
FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1 FROM SezonFiyati s
        WHERE s.oda_tipi_id = NEW.oda_tipi_id
          AND s.sezon_id <> OLD.sezon_id
          AND NEW.baslangic <= s.bitis
          AND NEW.bitis >= s.baslangic
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu oda tipi icin sezon tarihleri cakisiyor.';
    END IF;
END$$    

DELIMITER ;

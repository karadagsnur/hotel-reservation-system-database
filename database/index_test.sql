-- ============================================================================
-- Dosya: index_test.sql
-- Aciklama: Indeksli / indekssiz sorgu suresi karsilastirmasi
-- Not: Gercek tablolara dokunmaz. 200.000 satirlik deneme tablolari olusturur,
--      test bitince siler.
-- ============================================================================

USE otel_rezervasyon;
SET NAMES utf8mb4;
SET SESSION cte_max_recursion_depth = 200000;

DROP TABLE IF EXISTS test_rezervasyon;
DROP TABLE IF EXISTS test_misafir;
DROP TABLE IF EXISTS test_oda;

-- 1. Deneme tablolari (bilerek indekssiz)
CREATE TABLE test_rezervasyon (
    rezervasyon_id INT UNSIGNED NOT NULL PRIMARY KEY,
    misafir_id     INT UNSIGNED NOT NULL,
    oda_id         INT UNSIGNED NOT NULL,
    giris_tarihi   DATE         NOT NULL,
    cikis_tarihi   DATE         NOT NULL
) ENGINE=InnoDB;

CREATE TABLE test_misafir (
    misafir_id INT UNSIGNED NOT NULL PRIMARY KEY,
    ad         VARCHAR(50)  NOT NULL,
    email      VARCHAR(100) COLLATE utf8mb4_0900_ai_ci NOT NULL
) ENGINE=InnoDB;

CREATE TABLE test_oda (
    oda_id INT UNSIGNED NOT NULL PRIMARY KEY,
    oda_no VARCHAR(10)  NOT NULL,
    kat    TINYINT      NOT NULL
) ENGINE=InnoDB;

-- 2. Her tabloya 200.000 satir (500 oda x 400 rezervasyon)
INSERT INTO test_rezervasyon
WITH RECURSIVE s (n) AS (SELECT 0 UNION ALL SELECT n + 1 FROM s WHERE n < 199999)
SELECT n + 1, 1 + n % 5000, 1 + n % 500,
       '2020-01-01' + INTERVAL (n DIV 500) * 7 DAY,
       '2020-01-01' + INTERVAL (n DIV 500) * 7 + 3 DAY
  FROM s;

INSERT INTO test_misafir
WITH RECURSIVE s (n) AS (SELECT 1 UNION ALL SELECT n + 1 FROM s WHERE n < 200000)
SELECT n, CONCAT('Misafir', n), CONCAT('misafir', n, '@example.com') FROM s;

INSERT INTO test_oda
WITH RECURSIVE s (n) AS (SELECT 1 UNION ALL SELECT n + 1 FROM s WHERE n < 200000)
SELECT n, CONCAT('T', n), n % 20 FROM s;

ANALYZE TABLE test_rezervasyon, test_misafir, test_oda;

-- 3. INDEKSSIZ sorgular
SELECT 'INDEKSSIZ 1: tarih cakismasi' AS test;
EXPLAIN ANALYZE
SELECT COUNT(*) FROM test_rezervasyon
 WHERE oda_id = 250 AND giris_tarihi < '2026-12-25' AND cikis_tarihi > '2026-12-20';

SELECT 'INDEKSSIZ 2: misafir e-postasi' AS test;
EXPLAIN ANALYZE
SELECT * FROM test_misafir WHERE email = 'misafir150000@example.com';

SELECT 'INDEKSSIZ 3: oda numarasi' AS test;
EXPLAIN ANALYZE
SELECT * FROM test_oda WHERE oda_no = 'T150000';

-- 4. Gercek semadaki sutunlara indeks ekle
--    (Semada email ve oda_no UNIQUE'tir. Burada normal indeks kullanilir, cunku
--     UNIQUE'te MySQL satiri plan asamasinda okur ve sure 0 gorunur.)
CREATE INDEX idx_test_rez_oda_tarih ON test_rezervasyon (oda_id, giris_tarihi, cikis_tarihi);
CREATE INDEX idx_test_misafir_email ON test_misafir (email);
CREATE INDEX idx_test_oda_no ON test_oda (oda_no);
ANALYZE TABLE test_rezervasyon, test_misafir, test_oda;

-- 5. INDEKSLI: ayni sorgular
SELECT 'INDEKSLI 1: tarih cakismasi' AS test;
EXPLAIN ANALYZE
SELECT COUNT(*) FROM test_rezervasyon
 WHERE oda_id = 250 AND giris_tarihi < '2026-12-25' AND cikis_tarihi > '2026-12-20';

SELECT 'INDEKSLI 2: misafir e-postasi' AS test;
EXPLAIN ANALYZE
SELECT * FROM test_misafir WHERE email = 'misafir150000@example.com';

SELECT 'INDEKSLI 3: oda numarasi' AS test;
EXPLAIN ANALYZE
SELECT * FROM test_oda WHERE oda_no = 'T150000';

-- 6. Temizlik
DROP TABLE test_rezervasyon;
DROP TABLE test_misafir;
DROP TABLE test_oda;

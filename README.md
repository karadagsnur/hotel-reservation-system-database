# 🌙 Yakamoz Otel – Otel Rezervasyon ve Konaklama Yönetim Sistemi

Bir otelin **oda, oda tipi, misafir, rezervasyon, konaklama, ödeme, ek hizmet ve personel** süreçlerini yöneten bir sistemdir. Proje; ilişkisel veritabanı tasarımı, normalizasyon, çok tablolu SQL, tarih aralığı kontrolü, **TRIGGER, STORED PROCEDURE, VIEW, TRANSACTION** ve **indeksleme** kavramlarını uygulamalı öğrenmek amacıyla geliştirilmiştir. Veritabanının üzerinde **Spring Boot ile yazılmış bir REST API** ve **HTML/CSS/JavaScript arayüzü** bulunur.

---

## 👥 Grup Bilgileri

**Grup No:** 21

| Ad Soyad | Öğrenci No | GitHub |
|---|---|---|
| Sude Nur KARADAĞ | 455126 | `karadagsnur` |
| Sahil Deniz SEZGİN | 455094 | `sahildenizsezgin-jpg` |

> Sahil'in commit'leri GitHub'da üç farklı adla görünür (`sahildenizsezgin-jpg`, `Sahil Deniz Sezgin`, `sahil`); üçü de aynı kişidir.

---

## 🛠 Kullanılan Teknolojiler

| Katman | Teknoloji |
|---|---|
| Veritabanı | **MySQL 8** |
| Backend | **Java 21** + **Spring Boot 4.2** |
| Derleme | **Maven** (Maven Wrapper: `./mvnw`) |
| Veri erişimi | **Spring Data JPA (Hibernate)** + `JdbcTemplate` (stored procedure ve view çağrıları için) |
| Kimlik doğrulama | **Spring Security** + **JWT** (`jjwt` 0.13) + `BCryptPasswordEncoder` |
| Doğrulama | Spring Validation (`jakarta.validation`) |
| API dokümantasyonu | **springdoc-openapi** (Swagger UI, JWT destekli) + Postman koleksiyonu |
| Test | JUnit 5 + Spring Boot Test (38 test) |
| Frontend | HTML / CSS / JavaScript (framework yok), VS Code Live Server |

---

## 📌 En Önemli İş Kuralları

1. **Aynı oda, çakışan tarihlerde iki kez rezerve edilemez.** Kural **veritabanı seviyesinde** trigger ile uygulanır. Trigger'ın fırlattığı `SQLSTATE '45000'` hatası backend'de yakalanır ve trigger'ın kendi mesajıyla `409 Conflict` olarak döndürülür.
   Çakışma koşulu: `yeniGiris < mevcutCikis AND yeniCikis > mevcutGiris` (iptal edilen rezervasyonlar sayılmaz).
   Aynı anda gelen iki rezervasyonun ikisinin birden kabul edilmesini önlemek için trigger ilgili odayı `FOR UPDATE` ile kilitler.
2. **Oda kapasitesi aşılamaz.** Kişi sayısı oda tipinin kapasitesinden fazlaysa trigger reddeder.
3. **Oda fiyatı sezona göre değişir.** Toplam tutar = *her gecenin sezon fiyatının toplamı* (sezon yoksa temel fiyat) + ek hizmetler.
4. **Check-out tek bir transaction içinde yapılır.** `sp_checkout` konaklamayı kapatır ve ödemeyi kaydeder; oda durumunu trigger günceller. Ödenen toplam tutar borcu (her gecenin sezon fiyatı + ek hizmetler) karşılamıyorsa check-out reddedilir. Herhangi bir adım başarısız olursa `ROLLBACK` yapılır.
5. **Giriş tarihi geçmiş bir rezervasyon iptal edilemez;** yalnızca "onaylandı" ya da "beklemede" durumundaki ileri tarihli rezervasyonlar iptal edilebilir.

---

## 🗄 Veritabanı Tasarımı

**3NF**'e uygun, **13 tablo**:

| # | Tablo | Açıklama |
|---|---|---|
| 1 | `OdaTipi` | Standart / Aile / Suit; kapasite, açıklama, temel fiyat |
| 2 | `Oda` | Oda numarası, kat, oda tipi, durum (müsait / dolu / temizlikte / bakımda) |
| 3 | `SezonFiyati` | Oda tipine göre sezon başlangıç-bitiş ve gecelik fiyat |
| 4 | `Misafir` | Ad, soyad, TC/pasaport, telefon, e-posta, doğum tarihi |
| 5 | `Kullanici` | Kullanıcı adı, BCrypt şifre özeti, rol (misafir / resepsiyon / yönetici) |
| 6 | `Personel` | Ad, soyad, görev, telefon, işe giriş tarihi |
| 7 | `Rezervasyon` | Misafir, oda, giriş-çıkış tarihi, kişi sayısı, durum, oluşturma zamanı |
| 8 | `Konaklama` | Check-in / check-out zamanı, işlemi yapan personel |
| 9 | `EkHizmet` | Kahvaltı, havalimanı transferi, SPA, çamaşır ve birim fiyatı |
| 10 | `KonaklamaHizmeti` | Konaklama ↔ ek hizmet (adet, tarih) |
| 11 | `Odeme` | Ödeme tutarı, yöntemi, tarihi |
| 12 | `TemizlikKaydi` | Oda, personel, zaman, not, durum |
| 13 | `IslemLog` | Rezervasyon ve ödeme değişikliklerinin günlüğü (eski / yeni değer JSON olarak) |

- 📐 **ER diyagramı:** [`docs/erdiagramhotel.md`](docs/erdiagramhotel.md)
- 📄 **Normalizasyon raporu:** [`docs/normalizasyon_raporu.md`](docs/normalizasyon_raporu.md)

---

## ⚙️ Veritabanı Nesneleri

### Trigger'lar (18 adet) – [`database/triggers.sql`](database/triggers.sql)

| Konu | Trigger'lar | Görev |
|---|---|---|
| Çakışma | `trg_rezervasyon_cakisma_onle_insert`, `..._update` | Çakışan tarihli rezervasyonu engeller |
| Kapasite | `trg_rezervasyon_kapasite_insert`, `..._update` | Kişi sayısı oda kapasitesini aşamaz |
| Check-in | `trg_konaklama_checkin_kontrol`, `trg_konaklama_checkin_oda_dolu` | Uygun olmayan check-in'i engeller; oda **dolu**, rezervasyon **konaklamada** olur |
| Check-out | `trg_konaklama_checkout_oda_temizlikte` | Oda **temizlikte**, rezervasyon **tamamlandı** olur |
| Geri alma | `trg_konaklama_silme_oda_geri_al` | Silinen konaklamada oda ve rezervasyon durumunu geri alır |
| Temizlik | `trg_temizlik_insert`, `trg_temizlik_update` | Temizlik tamamlanınca oda **müsait** olur |
| Sezon | `trg_sezon_cakisma_insert`, `..._update` | Aynı oda tipinde sezon tarihleri çakışamaz |
| Log | `trg_rezervasyon_log_insert/update/delete`, `trg_odeme_log_insert/update/delete` | Her değişikliği `IslemLog`'a yazar |

### Stored Procedure'ler

| Ad | Dosya | Görev |
|---|---|---|
| `sp_bos_odalar(giris, cikis, oda_tipi_id)` | [`procedure_bosodalar.sql`](database/procedure_bosodalar.sql) | Tarih aralığı ve oda tipine göre boş odalar |
| `sp_konaklama_toplam_tutar(konaklama_id)` | [`procedure_sp_konaklama_toplam_tutar.sql`](database/procedure_sp_konaklama_toplam_tutar.sql) | Gece gece sezon fiyatı + ek hizmetler, ödenen ve kalan tutar |
| `sp_aylik_rapor(yil, ay)` | [`sp_aylik_rapor_procedures.sql`](database/sp_aylik_rapor_procedures.sql) | Aylık doluluk oranı ve gelir |
| `sp_checkout(konaklama_id, odeme_tutari, yontem)` | [`procedure_sp_checkout.sql`](database/procedure_sp_checkout.sql) | Transaction içinde check-out; hata olursa `ROLLBACK` |

### View'lar – [`database/views.sql`](database/views.sql)

| Ad | Görev |
|---|---|
| `vw_bugun_giris_cikis` | Bugün giriş ve çıkış yapacak misafirler |
| `vw_oda_durum` | Oda bazında güncel durum ve son temizlik zamanı |

### İndeksler

| İndeks | Amaç |
|---|---|
| `idx_rezervasyon_oda_tarih (oda_id, giris_tarihi, cikis_tarihi)` | Çakışma kontrolü ve boş oda araması |
| `uq_oda_no (oda_no)` – UNIQUE | Oda numarasıyla arama |
| `uq_misafir_email (email)` – UNIQUE | E-postayla arama, tekrar eden kaydı önleme |

**İndeksli / indekssiz karşılaştırma** ([`database/index_test.sql`](database/index_test.sql), 200.000 satırlık test tabloları):

| Sorgu | İndekssiz | İndeksli |
|---|---|---|
| Tarih çakışması (oda + tarih aralığı) | 38,7 ms | 0,14 ms |
| E-postayla misafir arama | 58,8 ms | 0,018 ms |
| Oda numarasıyla arama | 40,3 ms | 0,016 ms |

### Örnek Veri
- [`database/seed.sql`](database/seed.sql): temel veri ve demo hesaplar
- [`database/seed_buyuk.sql`](database/seed_buyuk.sql): **20 oda, 50 misafir, 215 rezervasyon**

---

## 🔌 Backend (Spring Boot REST API)

**Katmanlı mimari:** `Entity → Repository → Service → Controller` (+ `DTO`, `Security`, `Exception`)

| Katman | Sorumluluk |
|---|---|
| **Entity** | 13 tablonun JPA karşılığı |
| **Repository** | `JpaRepository` ile tablo erişimi |
| **Service** | İş kuralları, `@Transactional`; prosedür ve view'lar `JdbcTemplate` ile çağrılır |
| **Controller** | REST adresleri, `@Valid` ile giriş doğrulama |
| **DTO** | İstek / yanıt nesneleri (`record`) |
| **Security** | JWT filtresi, rol bazlı yetki (`MISAFIR`, `RESEPSIYON`, `YONETICI`), CORS |
| **Exception** | `GlobalExceptionHandler`: trigger hatası → 409, doğrulama → 400, yetki → 401/403, bulunamadı → 404 |

### Adresler

| Metot | Adres | Rol | Açıklama |
|---|---|---|---|
| POST | `/api/auth/register` | herkes | Misafir kaydı |
| POST | `/api/auth/login` | herkes | Giriş, JWT döner |
| GET | `/api/odalar/bos?giris=&cikis=&odaTipiId=` | giriş yapmış | Boş odalar (`sp_bos_odalar`) |
| POST | `/api/rezervasyonlar` | misafir | Rezervasyon oluştur (çakışma ve kapasite trigger'ları) |
| GET | `/api/rezervasyonlar/benim` | misafir | Rezervasyon geçmişi |
| POST | `/api/rezervasyonlar/{id}/iptal` | misafir | Rezervasyon iptali |
| GET | `/api/resepsiyon/bugun` | resepsiyon | Günlük giriş/çıkış (`vw_bugun_giris_cikis`) |
| GET | `/api/resepsiyon/oda-durumu` | resepsiyon | Oda durumları (`vw_oda_durum`) |
| POST | `/api/resepsiyon/konaklamalar` | resepsiyon | Check-in |
| POST | `/api/resepsiyon/konaklamalar/{id}/hizmetler` | resepsiyon | Ek hizmet ekle |
| POST | `/api/resepsiyon/konaklamalar/{id}/odemeler` | resepsiyon | Ödeme al |
| GET | `/api/resepsiyon/konaklamalar/{id}/hesap` | resepsiyon | Hesap (`sp_konaklama_toplam_tutar`) |
| POST | `/api/resepsiyon/konaklamalar/{id}/checkout` | resepsiyon | Check-out (`sp_checkout`, ROLLBACK) |
| GET | `/api/resepsiyon/temizlik/bekleyen` | resepsiyon | Bekleyen temizlikler |
| POST | `/api/resepsiyon/temizlik` | resepsiyon | Temizlik kaydı |
| POST | `/api/resepsiyon/temizlik/{id}/tamamla` | resepsiyon | Temizliği tamamla (trigger odayı müsait yapar) |
| GET, POST, PUT, DELETE | `/api/yonetici/oda-tipleri`, `/odalar`, `/sezon-fiyatlari`, `/ek-hizmetler`, `/personel` | yönetici | Yönetim (CRUD) |
| GET | `/api/yonetici/rapor/aylik?yil=&ay=` | yönetici | Aylık rapor (`sp_aylik_rapor`) |
| GET | `/api/yonetici/islem-loglari` | yönetici | Son 50 işlem logu |

`/api/resepsiyon/**` adreslerine yönetici de erişebilir.

---

## 🖥 Frontend

| Sayfa | İçerik |
|---|---|
| `index.html` | Yakamoz Otel ana sayfası: fotoğraf slaytları, oda tipleri, ek hizmetler |
| `giris.html` | Giriş; role göre ilgili panele yönlendirir |
| `kayit.html` | Yeni misafir kaydı |
| `misafir.html` | Boş oda arama, rezervasyon yapma, Rezervasyonlarım ve iptal |
| `resepsiyon.html` | Günlük giriş/çıkış, oda durumları, check-in, ek hizmet, ödeme, hesap, check-out, temizlik |
| `yonetici.html` | Aylık rapor; oda tipi, oda, sezon fiyatı, ek hizmet ve personel yönetimi; işlem logları |

Ortak kod `frontend/js/api.js` içindedir (istek gönderme, token saklama, rol kontrolü).

---

## 📁 Klasör Yapısı

```
hotel-reservation-system-database/
├── README.md
├── database/
│   ├── hotel_schema.sql                          # 13 tablo, kısıtlar, indeksler
│   ├── triggers.sql                              # 18 trigger
│   ├── procedure_bosodalar.sql
│   ├── procedure_sp_konaklama_toplam_tutar.sql
│   ├── sp_aylik_rapor_procedures.sql
│   ├── procedure_sp_checkout.sql
│   ├── views.sql
│   ├── seed.sql                                  # temel veri ve demo hesaplar
│   ├── seed_buyuk.sql                            # 20 oda, 50 misafir, 215 rezervasyon
│   └── index_test.sql                            # indeks karşılaştırması
├── backend/
│   ├── pom.xml
│   ├── mvnw, mvnw.cmd
│   └── src/
│       ├── main/java/com/grup21/otel/
│       │   ├── OtelApplication.java
│       │   ├── config/        # JPA ve Swagger (OpenAPI) ayarları
│       │   ├── entity/        # 13 JPA entity
│       │   ├── repository/
│       │   ├── dto/
│       │   ├── service/
│       │   ├── controller/
│       │   ├── security/      # JwtService, JwtAuthFilter, SecurityConfig
│       │   └── exception/     # GlobalExceptionHandler
│       ├── main/resources/
│       │   └── application-example.properties
│       └── test/java/com/grup21/otel/            # 38 JUnit testi
├── frontend/
│   ├── index.html, giris.html, kayit.html
│   ├── misafir.html, resepsiyon.html, yonetici.html
│   ├── css/style.css
│   ├── js/api.js, misafir.js, yonetici.js
│   └── img/
└── docs/
    ├── erdiagramhotel.md
    ├── normalizasyon_raporu.md
    └── otel_api.postman_collection.json
```

> `hastane.diagram.pdf`, dersin ayrı bir ödevi olan hastane ER diyagramıdır.

---

## 🚀 Kurulum

### Gereksinimler
- JDK 21
- MySQL 8
- Maven gerekmez; projedeki Maven Wrapper (`./mvnw`) kullanılır.
- Frontend için VS Code ve **Live Server** eklentisi

### 1. Veritabanı
Dosyaları **bu sırayla** çalıştırın (MySQL Workbench'te açıp çalıştırabilir ya da terminali kullanabilirsiniz):

```bash
mysql -u root -p < database/hotel_schema.sql
mysql -u root -p < database/triggers.sql
mysql -u root -p < database/procedure_bosodalar.sql
mysql -u root -p < database/procedure_sp_konaklama_toplam_tutar.sql
mysql -u root -p < database/sp_aylik_rapor_procedures.sql
mysql -u root -p < database/procedure_sp_checkout.sql
mysql -u root -p < database/views.sql
mysql -u root -p < database/seed.sql
mysql -u root -p < database/seed_buyuk.sql
```

Veritabanının adı `otel_rezervasyon`'dur. Denemelerden sonra veriyi sıfırlamak için `seed.sql` ve `seed_buyuk.sql` dosyalarını yeniden çalıştırmanız yeterlidir.

### 2. Backend

```bash
cd backend
cp src/main/resources/application-example.properties src/main/resources/application.properties
```

`application.properties` içinde iki değeri değiştirin:
- `MYSQL_SIFREN` → kendi MySQL şifreniz
- `JWT_ANAHTARI` → en az 32 karakterlik rastgele bir anahtar (örneğin `openssl rand -base64 48` çıktısı)

> ⚠️ `application.properties` `.gitignore` içindedir; şifre ve anahtar depoya **girmez**. Depoda yalnızca `application-example.properties` bulunur.

```bash
./mvnw spring-boot:run     # sunucuyu başlatır (http://localhost:8080)
./mvnw test                # 38 testi çalıştırır
```

- **Swagger:** http://localhost:8080/swagger-ui.html (sağ üstteki **Authorize** düğmesine login'den alınan token yapıştırılır)
- **Postman:** `docs/otel_api.postman_collection.json` dosyasını Import edin; klasörleri sırayla çalıştırın.

### 3. Frontend
VS Code'da `frontend/index.html` dosyasına sağ tıklayın → **Open with Live Server**. Sayfa `http://127.0.0.1:5500` adresinde açılır. Backend yalnızca bu adrese izin verir (CORS), bu yüzden dosyayı çift tıklayarak açmayın.

### Demo Hesaplar
Hepsinin şifresi: **`demo1234`**

| Kullanıcı adı | Rol |
|---|---|
| `nur_misafir`, `sahil_misafir`, `furkan_misafir` | Misafir |
| `sefa_resepsiyon` | Resepsiyon |
| `hayrunnisa_yonetici` | Yönetici |

---

## 🧪 Test ve Teslim Edilecekler

- [x] 38 JUnit testi (rezervasyon, çakışma, kapasite, iptal, check-in/out, ROLLBACK, yönetici, temizlik, JWT)
- [x] Postman koleksiyonu ve JWT destekli Swagger
- [x] SQL betikleri (tablolar, trigger'lar, prosedürler, view'lar, örnek veri, indeks testi)
- [x] ER diyagramı ve normalizasyon raporu
- [x] Rapor (ER, normalizasyon, test senaryoları, indeks karşılaştırması) – [`docs/rapor.pdf`](docs/rapor.pdf)
- [x] Tanıtım videosu (YouTube):
  - [x] Çakışan rezervasyon denemesi (trigger → `409 Conflict`)
  - [x] Başarısız check-out'ta ROLLBACK
  - [x] Trigger'ların çalışması (oda durumu, temizlik, IslemLog)

**Video bağlantısı:** https://youtu.be/n42KV2z_4FQ

---

## 📋 İlerleme Durumu

- [x] Repo açıldı, hknaydin collaborator olarak eklendi
- [x] ER diyagramı ve normalizasyon
- [x] Tablo DDL'leri (13 tablo)
- [x] Trigger'lar (18 adet)
- [x] Stored procedure'ler (4 adet)
- [x] View'lar (2 adet)
- [x] Transaction (check-out, ROLLBACK)
- [x] İndeksleme ve süre karşılaştırması
- [x] Örnek veri (20 oda / 50 misafir / 215 rezervasyon)
- [x] Backend (Entity → Repository → Service → Controller, JWT, roller)
- [x] Frontend (ana sayfa, giriş/kayıt, misafir, resepsiyon, yönetici)
- [x] Rapor
- [x] Video

### ⭐ Ek Puan (+10) – isteğe bağlı
- [ ] E-posta bildirimi
- [ ] Çoklu otel desteği
- [ ] Raporların grafikle gösterimi

---

## 🖼 Görseller

Ana sayfadaki fotoğraflar yalnızca ders projesinde tanıtım amacıyla kullanılmıştır.

---

## 📝 Lisans

Bu proje ders kapsamında eğitim amaçlı geliştirilmiştir.

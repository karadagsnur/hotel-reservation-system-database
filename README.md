# 🏨 Otel Rezervasyon ve Konaklama Yönetim Sistemi

Bir otelin **oda, oda tipi, misafir, rezervasyon, konaklama, ödeme, ek hizmet ve personel** süreçlerini yöneten bir sistemdir. Proje; ilişkisel veritabanı tasarımı, normalizasyon, çok tablolu SQL, tarih aralığı kontrolü, **TRIGGER, STORED PROCEDURE, VIEW, TRANSACTION** ve **indeksleme** kavramlarını uygulamalı öğrenmek amacıyla geliştirilmektedir. Veritabanının üzerine **Spring Boot ile REST API** ve kullanıcı arayüzü eklenecektir.

---

## 👥 Grup Bilgileri

**Grup No:** 21

| Ad Soyad | Öğrenci No |
|---|---|
| Sude Nur KARADAĞ | 455126 |
| Sahil Deniz SEZGİN | 455094 |

---

## 🛠 Kullanılan Teknolojiler

| Katman | Teknoloji |
|---|---|
| Veritabanı | **MySQL 8.x** |
| Backend | **Java 17+** + **Spring Boot 3.x** (Spring Web) |
| Derleme / bağımlılık yönetimi | **Maven** (Maven Wrapper ile) |
| Veri erişimi | **Spring Data JPA (Hibernate)** + `JdbcTemplate` / `StoredProcedureQuery` (stored procedure ve view çağrıları için) |
| Veritabanı sürücüsü | `mysql-connector-j` |
| Kimlik doğrulama / yetkilendirme | **Spring Security** + JWT (`jjwt`) + `BCryptPasswordEncoder` |
| Doğrulama | Spring Validation (`jakarta.validation`) |
| API dokümantasyonu | **springdoc-openapi** (Swagger UI) + Postman koleksiyonu |
| Test | JUnit 5 + Spring Boot Test + MockMvc |
| Frontend | HTML / CSS / JavaScript (veya React) |

---

## 📌 En Önemli İş Kuralları

1. **Aynı oda, çakışan tarihlerde iki kez rezerve edilemez.** Bu kural yalnızca uygulama kodunda değil, **veritabanı seviyesinde (TRIGGER + kontrol prosedürü)** uygulanır. Trigger'ın fırlattığı `SQLSTATE '45000'` hatası Spring tarafında yakalanır ve `409 Conflict` olarak döndürülür.
   Çakışma koşulu: `yeniGiris < mevcutCikis AND yeniCikis > mevcutGiris`
2. **Oda fiyatı sezona göre değişir.** Toplam tutar = *her gecenin sezon fiyatının toplamı* + ek hizmetler.
3. **Check-out tek bir transaction içinde** yapılır; herhangi bir adım başarısız olursa `ROLLBACK`. Servis katmanında `@Transactional` ile sarmalanır, veritabanı tarafında `sp_checkout` prosedürü ile çağrılır.

---

## 🗄 Veritabanı Tasarımı

En az **3NF**'e uygun, **13 tablo**:

| # | Tablo | Açıklama |
|---|---|---|
| 1 | `OdaTipi` | Standart/deluxe/suit, kapasite, açıklama, temel fiyat |
| 2 | `Oda` | Oda numarası, kat, oda tipi, durum (müsait / dolu / temizlikte / bakımda) |
| 3 | `SezonFiyati` | Oda tipine göre sezon başlangıç-bitiş ve gecelik fiyat |
| 4 | `Misafir` | Ad, soyad, TC/pasaport, telefon, e-posta, doğum tarihi |
| 5 | `Kullanici` | Giriş bilgileri, rol (misafir / resepsiyon / yönetici) |
| 6 | `Personel` | Ad, soyad, görev, işe giriş tarihi |
| 7 | `Rezervasyon` | Misafir, oda, giriş-çıkış tarihi, kişi sayısı, durum (beklemede / onaylandı / konaklamada / tamamlandı / iptal), oluşturma zamanı |
| 8 | `Konaklama` | Check-in / check-out zamanı, işlemi yapan personel |
| 9 | `EkHizmet` | Kahvaltı, spa, çamaşır, otopark, oda servisi vb. ve birim fiyatı |
| 10 | `KonaklamaHizmeti` | Konaklama ↔️ ek hizmet (adet, tarih) |
| 11 | `Odeme` | Ödeme tutarı, yöntemi, tarihi |
| 12 | `TemizlikKaydi` | Oda, personel, tarih, durum |
| 13 | `IslemLog` | Rezervasyon ve ödeme değişiklik günlüğü |

📐 **ER Diyagramı:** [`docs/er-diyagrami.png`](docs/er-diyagrami.png) *(eklenecek)*

---

## ⚙️ Veritabanı Nesneleri

### Trigger'lar
| # | Ad | Görev |
|---|---|---|
| 1 | `trg_rezervasyon_cakisma` | Çakışan tarihli rezervasyonu `SIGNAL SQLSTATE '45000'` ile engeller (INSERT + UPDATE) |
| 2 | `trg_konaklama_oda_durum` | Check-in'de oda **dolu**, check-out'ta **temizlikte** olur |
| 3 | `trg_rezervasyon_log`, `trg_odeme_log` | Rezervasyon ve ödeme değişikliklerini `IslemLog`'a yazar |

### Stored Procedure'ler
| # | Ad | Görev |
|---|---|---|
| 1 | `sp_bos_odalar(giris, cikis, oda_tipi_id)` | Tarih aralığı + oda tipine göre boş odalar |
| 2 | `sp_konaklama_toplam_tutar(konaklama_id)` | Sezon fiyatları + ek hizmetlerin toplamı |
| 3 | `sp_aylik_rapor(yil, ay)` | Aylık doluluk oranı ve gelir |
| 4 | `sp_checkout(konaklama_id, odeme_tutari, yontem)` | Transaction ile check-out (konaklamayı kapat → ödemeyi kaydet → oda durumunu güncelle) |

### View'lar
| # | Ad | Görev |
|---|---|---|
| 1 | `vw_bugun_giris_cikis` | Bugün giriş ve çıkış yapacak misafirler |
| 2 | `vw_oda_durum` | Oda bazında güncel durum + son temizlik tarihi |

### İndeksler
- `Rezervasyon(oda_id, giris_tarihi, cikis_tarihi)`
- `Oda(oda_no)` — UNIQUE
- `Misafir(email)` — UNIQUE

İndeksli / indekssiz sorgu süresi karşılaştırması raporda yer alacaktır (`EXPLAIN` çıktıları dahil).

### Örnek Veri
En az **20 oda, 50 misafir, 200 rezervasyon** → [`database/04_seed.sql`](database/04_seed.sql)

---

## 🔌 Backend (Spring Boot REST API)

**Katmanlı mimari:** `Entity → Repository → Service → Controller` (+ `DTO`, `Security`, `Exception` katmanları)

| Katman | Sorumluluk | Spring karşılığı |
|---|---|---|
| **Entity** | Tabloların JPA modelleri | `@Entity`, `@Table`, `@ManyToOne`, `@OneToMany` |
| **Repository** | Veri erişimi, stored procedure ve view çağrıları | `JpaRepository`, `@Query(nativeQuery = true)`, `@Procedure`, `JdbcTemplate` |
| **Service** | İş mantığı, transaction yönetimi | `@Service`, `@Transactional` |
| **Controller** | REST endpoint'leri, giriş doğrulama | `@RestController`, `@RequestMapping`, `@Valid` |
| **DTO** | İstek / yanıt nesneleri (Entity dışarı sızdırılmaz) | `record` veya POJO + `jakarta.validation` |
| **Security** | JWT filtresi, rol kontrolü | `SecurityFilterChain`, `OncePerRequestFilter`, `@PreAuthorize` |
| **Exception** | Merkezi hata yönetimi | `@RestControllerAdvice`, `@ExceptionHandler` |

- **JWT tabanlı kimlik doğrulama**, **rol bazlı yetkilendirme** (`ROLE_MISAFIR`, `ROLE_RESEPSIYON`, `ROLE_YONETICI`) — `@PreAuthorize("hasRole('RESEPSIYON')")` ile metot seviyesinde
- Stored procedure ve view'lar **API üzerinden çağrılır** (`CALL sp_...` → `StoredProcedureQuery` / `@Procedure`, `SELECT * FROM vw_...` → native query / `JdbcTemplate`)
- Trigger hataları (`SQLSTATE 45000`) `GlobalExceptionHandler` içinde yakalanıp anlamlı HTTP yanıtına (`409 Conflict`) çevrilir
- Şifreler `BCryptPasswordEncoder` ile saklanır
- GET / POST / PUT / DELETE desteği

### Örnek Endpoint Planı

| Metot | Endpoint | Rol | Açıklama |
|---|---|---|---|
| POST | `/api/auth/register` | herkes | Misafir kaydı |
| POST | `/api/auth/login` | herkes | Giriş, JWT döner |
| GET | `/api/odalar/bos?giris=&cikis=&tip=` | misafir+ | `sp_bos_odalar` |
| POST | `/api/rezervasyonlar` | misafir+ | Rezervasyon oluştur (trigger kontrolü) |
| DELETE | `/api/rezervasyonlar/{id}` | misafir+ | Rezervasyon iptali |
| GET | `/api/rezervasyonlar/gecmis` | misafir | Geçmiş konaklamalar |
| GET | `/api/resepsiyon/bugun` | resepsiyon | `vw_bugun_giris_cikis` |
| POST | `/api/konaklamalar/checkin` | resepsiyon | Check-in |
| POST | `/api/konaklamalar/{id}/checkout` | resepsiyon | Transaction'lı check-out (`@Transactional` + `sp_checkout`) |
| POST | `/api/konaklamalar/{id}/hizmet` | resepsiyon | Ek hizmet ekle |
| POST | `/api/odemeler` | resepsiyon | Ödeme al |
| GET | `/api/odalar/durum` | resepsiyon+ | `vw_oda_durum` |
| CRUD | `/api/yonetici/odalar`, `/oda-tipleri`, `/sezon-fiyatlari`, `/ek-hizmetler`, `/personel` | yonetici | Yönetim paneli |
| GET | `/api/yonetici/rapor?yil=&ay=` | yonetici | `sp_aylik_rapor` |

---

## 🖥 Frontend

- **Misafir:** kayıt/giriş, boş oda arama, rezervasyon yapma/iptal, geçmiş konaklamalar
- **Resepsiyon:** günlük giriş/çıkış listesi, check-in / check-out, ek hizmet, ödeme
- **Yönetici:** oda, oda tipi, sezon fiyatı, ek hizmet, personel CRUD + aylık rapor

> Frontend, Spring Boot API'sine çağrı yapacağı için backend'de CORS yapılandırması (`WebMvcConfigurer` veya `CorsConfigurationSource`) yer alır.

---

## 📁 Klasör Yapısı

```
otel-yonetim-sistemi/
├── README.md
├── database/
│   ├── 01_schema.sql          # Tablolar (DDL)
│   ├── 02_triggers.sql
│   ├── 03_procedures_views.sql
│   ├── 04_seed.sql            # Örnek veri
│   └── 05_index_test.sql      # İndeks karşılaştırması
├── backend/
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/
│       ├── main/
│       │   ├── java/com/otel/yonetim/
│       │   │   ├── OtelYonetimApplication.java
│       │   │   ├── config/        # CORS, OpenAPI (Swagger) ayarları
│       │   │   ├── entity/        # JPA Entity (Oda, Rezervasyon, ...)
│       │   │   ├── dto/           # İstek / yanıt nesneleri
│       │   │   ├── repository/    # JpaRepository, SP / view çağrıları
│       │   │   ├── service/       # İş mantığı, @Transactional
│       │   │   ├── controller/    # REST controller'lar
│       │   │   ├── security/      # JWT filtresi, SecurityConfig, rol kontrolü
│       │   │   └── exception/     # GlobalExceptionHandler, özel hata sınıfları
│       │   └── resources/
│       │       ├── application.yml
│       │       └── application-example.yml
│       └── test/java/com/otel/yonetim/   # JUnit 5 + MockMvc testleri
├── frontend/
├── docs/
│   ├── er-diyagrami.png
│   ├── rapor.pdf
│   └── postman_collection.json
└── .gitignore
```

---

## 🚀 Kurulum

### Gereksinimler
- JDK 17+
- Maven 3.9+ (veya projedeki Maven Wrapper: `./mvnw`)
- MySQL 8+

### Adımlar

```bash
# 1. Depoyu klonla
git clone <repo-url>
cd otel-yonetim-sistemi

# 2. Veritabanını oluştur
mysql -u root -p < database/hotel_schema.sql
mysql -u root -p < database/triggers.sql
mysql -u root -p < database/procedure_bosodalar.sql
mysql -u root -p < database/procedure_sp_konaklama_toplam_tutar.sql
mysql -u root -p < database/sp_aylik_rapor_procedures.sql
mysql -u root -p < database/procedure_sp_checkout.sql
mysql -u root -p < database/views.sql
mysql -u root -p < database/seed.sql

# 3. Backend (Spring Boot)
cd backend
cp src/main/resources/application-example.yml src/main/resources/application.yml
# application.yml içindeki DB bilgilerini ve jwt.secret değerini düzenle
./mvnw spring-boot:run
```

**`application-example.yml`**
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/otel_rezervasyon?useSSL=false&serverTimezone=Europe/Istanbul&characterEncoding=UTF-8
    username: root
    password: ""
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: validate      # Şema SQL betikleriyle yönetilir, Hibernate dokunmaz
    show-sql: false
    open-in-view: false

jwt:
  secret: degistir_beni_en_az_32_karakterlik_gizli_anahtar
  expiration-ms: 86400000     # 1 gün

springdoc:
  swagger-ui:
    path: /api-docs
```

> ⚠️ `application.yml` gizli bilgiler içerdiği için `.gitignore`'a eklenmelidir; depoya yalnızca `application-example.yml` konur.

Swagger arayüzü: `http://localhost:8080/api-docs`

Testleri çalıştırmak için: `./mvnw test`

---

## 🧪 Test ve Teslim Edilecekler

- [ ] Postman / Swagger koleksiyonu
- [ ] Tanıtım videosu (YouTube) — şunlar gösterilecek:
  - [ ] Çakışan rezervasyon denemesi (trigger hatası → `409 Conflict`)
  - [ ] Başarısız check-out'ta ROLLBACK
  - [ ] Trigger'ların çalışması (oda durumu, IslemLog)
- [ ] SQL betiği (tablolar + trigger + prosedür + view + örnek veri)
- [ ] Rapor (ER diyagramı, normalizasyon, test senaryoları, indeks karşılaştırması)

**Video bağlantısı:** _eklenecek_

---

## 📋 İlerleme Durumu

- [x] Repo açıldı
- [x] hknaydin collaborator olarak davet edildi
- [x] ER diyagramı
- [ ] Tablo DDL'leri
- [ ] Trigger'lar
- [ ] Stored procedure'ler
- [ ] View'lar
- [ ] Transaction (check-out)
- [ ] İndeksleme + süre karşılaştırması
- [ ] Örnek veri (20 oda / 50 misafir / 200 rezervasyon)
- [ ] Backend (Spring Boot: Entity → Repository → Service → Controller + Spring Security JWT + roller)
- [ ] Frontend (misafir / resepsiyon / yönetici)
- [ ] Rapor ve video

### ⭐ Ek Puan (+10) — opsiyonel
- [ ] E-posta bildirimi (Spring Mail / `JavaMailSender`)
- [ ] Çoklu otel desteği
- [ ] Raporların grafikle gösterimi

---

## 📝 Lisans

Bu proje ders kapsamında eğitim amaçlı geliştirilmiştir.

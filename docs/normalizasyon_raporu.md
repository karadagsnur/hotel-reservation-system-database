# Normalizasyon Raporu: Otel Rezervasyon ve Konaklama Yönetim Sistemi

## 1. Normalizasyon nedir ve neden yapılır?

Normalizasyon, veri tekrarını azaltmak ve tutarsızlığı önlemek için tabloları kurallara göre ayırma işlemidir. Üç temel kuralı vardır:

- **1NF (birinci normal form):** Her hücrede tek bir değer bulunur, tekrar eden sütun grubu yoktur.
- **2NF:** 1NF sağlanır ve bileşik anahtarlı tablolarda hiçbir sütun anahtarın yalnızca bir parçasına bağlı değildir (kısmi bağımlılık yoktur).
- **3NF:** 2NF sağlanır ve anahtar olmayan hiçbir sütun, anahtar olmayan başka bir sütuna bağlı değildir (geçişli bağımlılık yoktur). Kısaca her sütun “anahtara, bütün anahtara ve yalnızca anahtara” bağlıdır.

Normalize edilmemiş bir tabloda üç tür anomali oluşur:

- **Ekleme anomalisi:** Yeni bir oda tipini tanıtmak için o tipten bir rezervasyon yapılması gerekir.
- **Güncelleme anomalisi:** Çift oda fiyatı değişince yüzlerce satır tek tek düzeltilir, biri unutulursa veri tutarsızlaşır.
- **Silme anomalisi:** Bir misafirin tek rezervasyonu silinince misafirin bilgileri de kaybolur.

## 2. Başlangıç hali: her şey tek tabloda (UNF)

Otelin kâğıt formunu olduğu gibi tek tabloya döktüğümüzü varsayalım:

**OtelKayit**(rezervasyon_no, misafir_ad, misafir_soyad, misafir_tc, misafir_telefon, misafir_email, oda_no, kat, oda_tipi_ad, kapasite, gecelik_fiyat, giris, cikis, ek_hizmetler, odeme_tutari, odeme_yontemi, temizleyen_personel)

Örnek satır: Ayşe Yılmaz, 205 numaralı Çift oda (kapasite 2, gecelik 2.500 TL), 10-13 Temmuz, ek_hizmetler hücresinde “Kahvaltı x2, Spa x1”.

Bu tablodaki sorunlar:

- ek_hizmetler hücresi birden fazla değer taşıyor.
- Misafir bilgileri her rezervasyonda yeniden yazılıyor.
- Oda tipinin kapasitesi ve fiyatı her satırda tekrarlanıyor.

## 3. Birinci normal form (1NF)

**Yapılan işlem:** ek_hizmetler hücresindeki liste ayrı satırlara açıldı. Her hizmet kendi satırında (hizmet_ad, adet, tarih, hizmet_birim_fiyat) yer alır ve her hücre tek değer içerir. Tablonun anahtarı bileşik hale gelir: **(rezervasyon_no, hizmet_ad)**.

**Kalan sorun:** Bir rezervasyonda 3 hizmet varsa misafir ve oda bilgileri 3 kez tekrar eder. Bu, kısmi bağımlılıklardan kaynaklanır ve bir sonraki adımda çözülür.

## 4. İkinci normal form (2NF)

Bileşik anahtar (rezervasyon_no, hizmet_ad) olduğu için kısmi bağımlılıklar aranır:

| Sütun(lar) | Neye bağlı? | Çözüm |
|---|---|---|
| hizmet_birim_fiyat | Yalnızca hizmet_ad | **EkHizmet** tablosu |
| misafir_*, oda_*, giris, cikis, ödeme alanları | Yalnızca rezervasyon_no | **Rezervasyon** tablosu |
| adet, tarih | İkisinin birlikte (hangi rezervasyonda hangi hizmet) | **KonaklamaHizmeti** ara tablosu |

Konaklama ile EkHizmet arasındaki ilişki çoka-çoktur (bir konaklamada çok hizmet, bir hizmet çok konaklamada). İlişkisel modelde çoka-çok ilişki doğrudan kurulamadığı için KonaklamaHizmeti ara tablosu oluşturulmuştur.

## 5. Üçüncü normal form (3NF)

Artık anahtar olmayan sütunlar arasındaki geçişli bağımlılıklar ayıklanır:

| Bağımlılık zinciri | Çözüm |
|---|---|
| rezervasyon_no → misafir_tc → ad, soyad, telefon, email | **Misafir** tablosu |
| rezervasyon_no → oda_no → kat, oda_tipi | **Oda** tablosu |
| oda_tipi → kapasite, açıklama, temel fiyat | **OdaTipi** tablosu |
| (oda_tipi, tarih aralığı) → gecelik_fiyat | **SezonFiyati** tablosu |
| konaklama → ödeme tutarı, yöntem, tarih (bir konaklamada birden çok ödeme olabilir) | **Odeme** tablosu |
| oda → temizleyen personel, temizlik zamanı (geçmiş tutulur) | **TemizlikKaydi** ve **Personel** tabloları |

**Önemli gözlem:** Gecelik fiyat yalnızca oda tipine bağlı değildir. Aynı tipin fiyatı sezona göre de değişir, bu yüzden fiyat (oda_tipi_id, baslangic) ikilisine bağlıdır ve ayrı bir SezonFiyati tablosunda tutulur. Fiyatı Oda tablosuna koysaydık aynı bilgi her odada tekrar ederdi. OdaTipi.temel_fiyat ise yalnızca oda tipine bağlıdır ve tanımlı sezon bulunmayan gecelerde kullanılır; bu yüzden OdaTipi tablosunda durması 3NF'ye uygundur.

**Ek ayrımlar:**

- **Rezervasyon ve Konaklama ayrı tablolardır.** Rezervasyon ileriye dönük bir niyettir (planlanan tarihler), Konaklama gerçekleşen olaydır (gerçek check-in/check-out zamanı). Her rezervasyon konaklamaya dönüşmez (iptal, gelmeme), bu yüzden tek tabloda birleştirilirse çok sayıda boş (NULL) alan oluşur.
- **Kullanici ayrı tablodur.** Giriş bilgisi (şifre, rol) ile kişi bilgisi (ad, TC, telefon) farklı varlıklardır. Kullanici yalnızca bir Misafir ya da bir Personel kaydına bağlanır; kişi bilgisi iki yerde tutulmaz. Misafir rolündeki kullanıcının yalnızca misafir_id'ye, personel rolündekinin yalnızca personel_id'ye bağlanması ck_kullanici_rol_baglanti CHECK kısıtıyla zorunlu kılınır.

## 6. Tablo tablo bağımlılık kontrolü

| Tablo | Birincil anahtar | Fonksiyonel bağımlılık | Sonuç |
|---|---|---|---|
| OdaTipi | oda_tipi_id | oda_tipi_id → ad, kapasite, aciklama, temel_fiyat (ad aday anahtar) | 3NF |
| Oda | oda_id | oda_id → oda_no, kat, oda_tipi_id, durum (oda_no aday anahtar). Kapasite ve fiyat Oda'da yok | 3NF |
| SezonFiyati | sezon_id | sezon_id → oda_tipi_id, sezon_adi, baslangic, bitis, gecelik_fiyat. (oda_tipi_id, baslangic) aday anahtar | 3NF |
| Misafir | misafir_id | misafir_id → ad, soyad, tc_pasaport, telefon, email, dogum_tarihi. tc_pasaport ve email aday anahtar | 3NF |
| Personel | personel_id | personel_id → ad, soyad, gorev, telefon, ise_giris_tarihi | 3NF |
| Kullanici | kullanici_id | kullanici_id → kullanici_adi, sifre_hash, rol, misafir_id, personel_id. Kişi bilgisi yok | 3NF |
| Rezervasyon | rezervasyon_id | rezervasyon_id → misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_zamani | 3NF |
| Konaklama | konaklama_id | konaklama_id → rezervasyon_id, personel_id, checkin_zamani, checkout_zamani, durum. rezervasyon_id aday anahtar. Oda rezervasyon üzerinden gelir, tekrar edilmez | 3NF (durum için bölüm 7'ye bak) |
| EkHizmet | hizmet_id | hizmet_id → ad, birim_fiyat | 3NF |
| KonaklamaHizmeti | id | id → konaklama_id, hizmet_id, adet, tarih. Aynı hizmet aynı gün birden çok kez alınabildiği için yapay anahtar kullanıldı | 3NF |
| Odeme | odeme_id | odeme_id → konaklama_id, tutar, yontem, tarih | 3NF |
| TemizlikKaydi | temizlik_id | temizlik_id → oda_id, personel_id, temizlik_zamani, notlar, durum | 3NF |
| IslemLog | log_id | log_id → tablo_adi, kayit_id, islem, eski_deger, yeni_deger, islem_zamani | 3NF (JSON alanları için bölüm 7'ye bak) |

Bölüm 7'de açıklanan bilinçli istisnalar dışında, anahtar olmayan her sütun yalnızca birincil anahtara bağlıdır; bu nedenle şema 3NF'ye uygun tasarlanmıştır. Aday anahtarlar UNIQUE kısıtıyla veritabanında zorunlu kılınmıştır.

## 7. Bilinçli tasarım kararları ve istisnalar

1. **Toplam tutar saklanmaz.** Konaklama toplamı (sezon fiyatları + ek hizmetler) türetilmiş bir değerdir. Saklansaydı fiyat ya da hizmet değiştiğinde tutarsızlaşırdı. Bu yüzden sp_konaklama_toplam_tutar prosedürü ile anlık hesaplanır. Odeme.tutar ise gerçekten yapılan ödemeyi gösterir, türetilmiş değil gerçek bir olaydır.
2. **Oda.durum bilinçli bir denormalizasyondur.** Bir odanın durumu aktif konaklamalardan türetilebilir, ancak “müsait odaları listele” gibi sık sorgular için sütun olarak tutulur ve trg_konaklama_checkin_oda_dolu, trg_konaklama_checkout_oda_temizlikte ve temizlik trigger'ları ile senkron tutulur. Bu, performans için yapılmış bilinçli bir ödündür.
3. **IslemLog'daki JSON alanları.** eski_deger ve yeni_deger değişiklik öncesi/sonrası satırın görüntüsünü tutan bir denetim (audit) kaydıdır. Bir günlük tablosu, kaynak tablo silinse bile geçmişi koruması gerektiği için bilerek hiçbir tabloya yabancı anahtarla bağlanmaz.
4. **Kullanıcı adı ile misafir e-postası ayrı alanlardır.** Misafir.email bir iletişim bilgisidir, Kullanici.kullanici_adi giriş kimliğidir. API kayıt sırasında kullanıcı adını e-posta ile aynı değerle doldurabilir ama iki sütun farklı bir olguyu temsil eder.
5. **Ek hizmet fiyatı geçmişi.** KonaklamaHizmeti'nde o günkü fiyat saklanmıyor, bu yüzden EkHizmet.birim_fiyat sonradan değişirse eski konaklamaların tutarı da değişir. İhtiyaç olursa KonaklamaHizmeti'ne uygulanan_fiyat sütunu eklenebilir. Bu sütun 3NF'yi bozmaz, çünkü değer yalnızca hizmete değil o günkü satışa bağlıdır.
6. **Normalizasyonla çözülemeyen kurallar.** İki rezervasyonun tarih çakışması ve aynı oda tipi için sezon aralıklarının çakışması şema yapısıyla ifade edilemez. Bunlar iş kuralıdır ve trigger'lar ile (trg_rezervasyon_cakisma_onle_insert / _update ve trg_sezon_cakisma_insert / _update) veritabanı seviyesinde korunur. Benzer şekilde, kişi sayısının oda kapasitesini aşmaması kuralı iki tabloya (Rezervasyon.kisi_sayisi ve OdaTipi.kapasite) bakmayı gerektirdiği için CHECK kısıtıyla yazılamaz; trg_rezervasyon_kapasite_insert / _update trigger'larıyla korunur.
7. **Konaklama.durum bilinçli bir tekrardır.** Çıkış zamanı boşsa konaklama devam ediyor, doluysa tamamlanmış demektir; yani durum, checkout_zamani sütunundan da anlaşılabilir. Sorguları kolaylaştırmak için ayrıca tutulur. İkisinin çelişmesi ck_konaklama_durum CHECK kısıtıyla engellenir.
8. **Rezervasyon.durum kısmen türetilmiş bir değerdir.** "konaklamada" ve "tamamlandi" durumları Konaklama tablosundan da anlaşılabilir. Misafir ekranında rezervasyonları hızlı listelemek için ayrıca tutulur ve check-in / check-out trigger'ları (trg_konaklama_checkin_oda_dolu, trg_konaklama_checkout_oda_temizlikte) tarafından otomatik güncellenir; elle değiştirilmesi gerekmez.

## 8. Sonuç

OtelKayit adlı tek tablo, sırasıyla 1NF, 2NF ve 3NF adımlarından geçirilerek 13 tabloya ayrılmıştır. Her olgu tek bir yerde tutulur: misafir bilgisi Misafir'de, oda tipi özellikleri OdaTipi'nde, sezon fiyatı SezonFiyati'nda. Böylece ekleme, güncelleme ve silme anomalileri ortadan kalkar. İlişkiler yabancı anahtarlarla, kurallar CHECK, UNIQUE ve trigger'larla veritabanı seviyesinde korunur. ER diyagramı docs/erdiagramhotel.md, tablo tanımları database/hotel_schema.sql dosyasındadır.

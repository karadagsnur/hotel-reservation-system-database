// Yonetici paneli: aylik rapor, CRUD ekranlari ve islem loglari.
// Ortak fonksiyonlar (apiIstek, yetkiKontrol, mesajGoster, cikisYap) js/api.js icinde.
// Butun adresler /api/yonetici/** altinda; backend yalnizca YONETICI rolune izin verir.

const Y = "/api/yonetici";

// Odalarin son hali (durum degistirirken oda no, kat ve tipi tekrar gondermek icin)
let sonOdalar = [];

// Sunucudan gelen yaziyi ekrana guvenle koymak icin (HTML olarak calismasin)
function guvenli(deger) {
    return String(deger ?? "-")
        .replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;").replaceAll("'", "&#39;");
}

function paraYaz(tutar) {
    return Number(tutar).toLocaleString("tr-TR", { style: "currency", currency: "TRY" });
}

function tarihYaz(t) {
    // "2027-02-01" -> "01.02.2027"
    if (!t) return "-";
    const [y, a, g] = t.slice(0, 10).split("-");
    return `${g}.${a}.${y}`;
}

function silDugmesi(adres, ad) {
    return `<button class="btn btn-sm btn-danger" onclick="sil('${adres}', '${guvenli(ad)}')">Sil</button>`;
}

// Bir listeyi tabloya yazar. satirFn her kayit icin <td>...</td> dizisini dondurur.
function tabloyaYaz(tbodyId, liste, sutunSayisi, satirFn) {
    document.getElementById(tbodyId).innerHTML = liste.length
        ? liste.map(k => `<tr>${satirFn(k)}</tr>`).join("")
        : `<tr><td colspan="${sutunSayisi}">Kayıt yok.</td></tr>`;
}

// ---------- Sayfa acilisi ----------
if (yetkiKontrol(["YONETICI"])) {
    document.getElementById("kullaniciBilgi").textContent = localStorage.getItem("kullaniciAdi") || "";

    // Rapor formu bu ayla baslasin
    const simdi = new Date();
    document.getElementById("raporYil").value = simdi.getFullYear();
    document.getElementById("raporAy").value = simdi.getMonth() + 1;

    hepsiniYukle();
}

async function hepsiniYukle() {
    await Promise.allSettled([
        odaTipleriniYukle(), odalariYukle(), sezonlariYukle(),
        hizmetleriYukle(), personeliYukle(), loglariYukle()
    ]);
}

// ---------- 1) Aylik rapor (sp_aylik_rapor) ----------
document.getElementById("raporForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    mesajGizle("alertBox");
    const yil = document.getElementById("raporYil").value;
    const ay = document.getElementById("raporAy").value;
    try {
        const r = await apiIstek(`${Y}/rapor/aylik?yil=${yil}&ay=${ay}`);
        document.getElementById("raporSonuc").innerHTML = `
            <table>
                <tr><th>Dönem</th><td>${r.ay}/${r.yil} (${r.gunSayisi} gün)</td></tr>
                <tr><th>Oda sayısı</th><td>${r.odaSayisi}</td></tr>
                <tr><th>Toplam oda-gecesi</th><td>${r.toplamOdaGecesi} (${r.odaSayisi} oda × ${r.gunSayisi} gün)</td></tr>
                <tr><th>Dolu oda-gecesi</th><td>${r.doluOdaGecesi}</td></tr>
                <tr><th>Doluluk</th><td><strong>%${r.dolulukYuzdesi}</strong></td></tr>
                <tr><th>Gelir</th><td><strong>${paraYaz(r.gelir)}</strong></td></tr>
            </table>`;
    } catch (err) {
        mesajGoster("alertBox", err.message, "error");
    }
});

// ---------- 2) Oda tipleri ----------
async function odaTipleriniYukle() {
    const tipler = await apiIstek(`${Y}/oda-tipleri`);
    tabloyaYaz("odaTipiTablo", tipler, 6, t => `
        <td>${t.odaTipiId}</td><td>${guvenli(t.ad)}</td><td>${t.kapasite} kişi</td>
        <td>${paraYaz(t.temelFiyat)}</td><td>${guvenli(t.aciklama)}</td>
        <td>${silDugmesi(`/oda-tipleri/${t.odaTipiId}`, t.ad)}</td>`);

    // Oda ve sezon formlarindaki "oda tipi" secim kutularini doldur
    const secenekler = tipler.map(t => `<option value="${t.odaTipiId}">${guvenli(t.ad)}</option>`).join("");
    document.querySelectorAll(".oda-tipi-sec").forEach(s => s.innerHTML = secenekler);
}

formuBagla("odaTipiForm", "/oda-tipleri", () => ({
    ad: deger("otAd"),
    kapasite: Number(deger("otKapasite")),
    temelFiyat: Number(deger("otFiyat")),
    aciklama: deger("otAciklama") || null
}), odaTipleriniYukle);

// ---------- 3) Odalar ----------
async function odalariYukle() {
    const odalar = await apiIstek(`${Y}/odalar`);
    tabloyaYaz("odaTablo", odalar, 5, o => {
        // Yonetici yalnizca musait <-> bakimda arasinda gecis yapabilir;
        // dolu ve temizlikte durumlarini trigger'lar yonetir.
        let durumDugmesi = "";
        if (o.durum === "musait") {
            durumDugmesi = `<button class="btn btn-sm btn-warning" onclick="odaDurumu(${o.odaId}, 'bakimda')">Bakıma al</button>`;
        } else if (o.durum === "bakimda") {
            durumDugmesi = `<button class="btn btn-sm btn-success" onclick="odaDurumu(${o.odaId}, 'musait')">Müsait yap</button>`;
        }
        return `
            <td>${guvenli(o.odaNo)}</td><td>${o.kat}</td><td>${guvenli(o.odaTipi?.ad)}</td>
            <td><span class="badge badge-info">${guvenli(o.durum)}</span></td>
            <td>${durumDugmesi} ${silDugmesi(`/odalar/${o.odaId}`, "Oda " + o.odaNo)}</td>`;
    });
    sonOdalar = odalar;
}

async function odaDurumu(odaId, yeniDurum) {
    mesajGizle("alertBox");
    const oda = sonOdalar.find(o => o.odaId === odaId);
    try {
        await apiIstek(`${Y}/odalar/${odaId}`, "PUT", {
            odaNo: oda.odaNo, kat: oda.kat, odaTipiId: oda.odaTipi.odaTipiId, durum: yeniDurum
        });
        mesajGoster("alertBox", `Oda ${oda.odaNo} artık "${yeniDurum}".`, "success");
        odalariYukle();
    } catch (err) {
        mesajGoster("alertBox", err.message, "error");
    }
}

formuBagla("odaForm", "/odalar", () => ({
    odaNo: deger("odaNo"),
    kat: Number(deger("odaKat")),
    odaTipiId: Number(deger("odaTipiSec"))
}), odalariYukle);

// ---------- 4) Sezon fiyatlari ----------
async function sezonlariYukle() {
    const sezonlar = await apiIstek(`${Y}/sezon-fiyatlari`);
    tabloyaYaz("sezonTablo", sezonlar, 6, s => `
        <td>${guvenli(s.odaTipi?.ad)}</td><td>${guvenli(s.sezonAdi)}</td>
        <td>${tarihYaz(s.baslangic)}</td><td>${tarihYaz(s.bitis)}</td>
        <td>${paraYaz(s.gecelikFiyat)}</td>
        <td>${silDugmesi(`/sezon-fiyatlari/${s.sezonId}`, s.sezonAdi)}</td>`);
}

// Ayni oda tipi icin cakisan sezon girilirse trigger reddeder, 409 mesaji gorunur
formuBagla("sezonForm", "/sezon-fiyatlari", () => ({
    odaTipiId: Number(deger("sezonOdaTipi")),
    sezonAdi: deger("sezonAdi"),
    baslangic: deger("sezonBaslangic"),
    bitis: deger("sezonBitis"),
    gecelikFiyat: Number(deger("sezonFiyat"))
}), sezonlariYukle);

// ---------- 5) Ek hizmetler ----------
async function hizmetleriYukle() {
    const hizmetler = await apiIstek(`${Y}/ek-hizmetler`);
    tabloyaYaz("hizmetTablo", hizmetler, 4, h => `
        <td>${h.hizmetId}</td><td>${guvenli(h.ad)}</td><td>${paraYaz(h.birimFiyat)}</td>
        <td>${silDugmesi(`/ek-hizmetler/${h.hizmetId}`, h.ad)}</td>`);
}

formuBagla("hizmetForm", "/ek-hizmetler", () => ({
    ad: deger("hizmetAd"),
    birimFiyat: Number(deger("hizmetFiyat"))
}), hizmetleriYukle);

// ---------- 6) Personel ----------
async function personeliYukle() {
    const personel = await apiIstek(`${Y}/personel`);
    tabloyaYaz("personelTablo", personel, 4, p => `
        <td>${guvenli(p.ad)} ${guvenli(p.soyad)}</td><td>${guvenli(p.gorev)}</td><td>${guvenli(p.telefon)}</td>
        <td>${silDugmesi(`/personel/${p.personelId}`, p.ad + " " + p.soyad)}</td>`);
}

formuBagla("personelForm", "/personel", () => ({
    ad: deger("pAd"),
    soyad: deger("pSoyad"),
    gorev: deger("pGorev"),
    telefon: deger("pTelefon") || null,
    iseGirisTarihi: deger("pGiris")
}), personeliYukle);

// ---------- 7) Islem loglari ----------
async function loglariYukle() {
    const loglar = await apiIstek(`${Y}/islem-loglari`);
    tabloyaYaz("logTablo", loglar, 6, l => `
        <td>${l.logId}</td><td>${guvenli(l.islemZamani?.replace("T", " "))}</td>
        <td>${guvenli(l.tabloAdi)}</td><td>${l.kayitId}</td>
        <td><span class="badge badge-info">${guvenli(l.islem)}</span></td>
        <td style="font-size: 0.8rem; word-break: break-all;">${guvenli(l.yeniDeger)}</td>`);
}

// ---------- Ortak yardimcilar ----------
function deger(id) {
    return document.getElementById(id).value.trim();
}

// Bir formu "Ekle" islemine baglar: gonder -> basariliysa formu temizle ve listeyi yenile.
// Hata gelirse (or. ayni ad 409, cakisan sezon 409, eksi fiyat 400) mesaji gosterir.
function formuBagla(formId, adres, veriFn, yenileFn) {
    document.getElementById(formId).addEventListener("submit", async (e) => {
        e.preventDefault();
        mesajGizle("alertBox");
        try {
            await apiIstek(`${Y}${adres}`, "POST", veriFn());
            mesajGoster("alertBox", "Kayıt eklendi ✅", "success");
            e.target.reset();
            await yenileFn();
            loglariYukle();
        } catch (err) {
            mesajGoster("alertBox", err.message, "error");
        }
    });
}

// Kullanilan bir kaydi silmeye calisirsak FOREIGN KEY reddeder ve 409 doner
async function sil(adres, ad) {
    if (!confirm(`"${ad}" silinsin mi?`)) return;
    mesajGizle("alertBox");
    try {
        await apiIstek(`${Y}${adres}`, "DELETE");
        mesajGoster("alertBox", `"${ad}" silindi.`, "success");
        hepsiniYukle();
    } catch (err) {
        mesajGoster("alertBox", `"${ad}" silinemedi: ${err.message}`, "error");
    }
}
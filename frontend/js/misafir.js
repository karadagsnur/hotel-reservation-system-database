// Misafir paneli: oda arama, rezervasyon yapma, rezervasyonlarim ve iptal.
// Ortak fonksiyonlar (apiIstek, yetkiKontrol, mesajGoster, cikisYap) js/api.js icinde.

// Son yapilan arama: rezervasyon yaparken ayni tarihleri kullanmak icin sakliyoruz
let sonArama = null;

// Sunucudan gelen yaziyi ekrana guvenle koymak icin (HTML olarak calismasin)
function guvenli(deger) {
    return String(deger ?? "-")
        .replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;").replaceAll("'", "&#39;");
}

function tarihYaz(t) {
    // "2027-02-01" -> "01.02.2027"
    if (!t) return "-";
    const [y, a, g] = t.split("-");
    return `${g}.${a}.${y}`;
}

function paraYaz(tutar) {
    return Number(tutar).toLocaleString("tr-TR", { style: "currency", currency: "TRY" });
}

function durumRozeti(durum) {
    const renk = {
        onaylandi: "badge-success",
        konaklamada: "badge-info",
        tamamlandi: "badge-info",
        beklemede: "badge-warning",
        iptal: "badge-danger"
    }[durum] || "badge-warning";
    return `<span class="badge ${renk}">${guvenli(durum)}</span>`;
}

// ---------- Sayfa acilisi ----------
if (yetkiKontrol(["MISAFIR"])) {
    document.getElementById("kullaniciBilgi").textContent = localStorage.getItem("kullaniciAdi") || "";

    // Gecmis bir tarih secilemesin: en erken bugun
    const bugun = new Date().toLocaleDateString("sv-SE"); // yerel saate gore YYYY-AA-GG
    document.getElementById("giris").min = bugun;
    document.getElementById("cikis").min = bugun;

    rezervasyonlariYukle();
}

// ---------- 1) Oda arama ----------
document.getElementById("aramaForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    mesajGizle("alertBox");

    const giris = document.getElementById("giris").value;
    const cikis = document.getElementById("cikis").value;
    const odaTipiId = document.getElementById("odaTipi").value;

    let adres = `/api/odalar/bos?giris=${giris}&cikis=${cikis}`;
    if (odaTipiId) adres += `&odaTipiId=${odaTipiId}`;

    const tbody = document.getElementById("odaTablo");
    try {
        const odalar = await apiIstek(adres);
        sonArama = { giris, cikis };
        tbody.innerHTML = odalar.length
            ? odalar.map(o => `
                <tr>
                    <td>${guvenli(o.odaNo)}</td>
                    <td>${guvenli(o.kat)}</td>
                    <td>${guvenli(o.odaTipi)}</td>
                    <td>${guvenli(o.kapasite)} kişi</td>
                    <td>${paraYaz(o.temelFiyat)}</td>
                    <td><input type="number" id="kisi-${o.odaId}" value="1" min="1" style="width: 5rem;"></td>
                    <td><button class="btn btn-sm btn-success" onclick="rezervasyonYap(${o.odaId}, '${guvenli(o.odaNo)}')">Rezervasyon yap</button></td>
                </tr>`).join("")
            : `<tr><td colspan="7">Bu tarihlerde boş oda yok.</td></tr>`;
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="7">Arama yapılamadı.</td></tr>`;
        mesajGoster("alertBox", err.message, "error");
    }
});

// ---------- 2) Rezervasyon yapma ----------
// Cakisma ve kapasite kontrolunu veritabanindaki trigger'lar yapar.
// Trigger reddederse backend 409 ve trigger'in mesajini dondurur; biz de o mesaji gosteriyoruz.
async function rezervasyonYap(odaId, odaNo) {
    mesajGizle("alertBox");
    if (!sonArama) return;

    const kisiSayisi = Number(document.getElementById(`kisi-${odaId}`).value);
    try {
        const r = await apiIstek("/api/rezervasyonlar", "POST", {
            odaId,
            girisTarihi: sonArama.giris,
            cikisTarihi: sonArama.cikis,
            kisiSayisi
        });
        mesajGoster("alertBox",
            `Rezervasyonunuz alındı ✅ No: ${r.rezervasyonId}, Oda ${r.odaNo}, ${tarihYaz(r.girisTarihi)} - ${tarihYaz(r.cikisTarihi)}`,
            "success");
        rezervasyonlariYukle();
    } catch (err) {
        mesajGoster("alertBox", `Oda ${odaNo}: ${err.message}`, "error");
    }
}

// ---------- 3) Rezervasyonlarim ----------
async function rezervasyonlariYukle() {
    const tbody = document.getElementById("rezervasyonTablo");
    try {
        const liste = await apiIstek("/api/rezervasyonlar/benim");
        tbody.innerHTML = liste.length
            ? liste.map(r => {
                // Yalnizca henuz gerceklesmemis rezervasyonlar iptal edilebilir (backend de kontrol ediyor)
                const iptalEdilebilir = r.durum === "onaylandi" || r.durum === "beklemede";
                const islem = iptalEdilebilir
                    ? `<button class="btn btn-sm btn-danger" onclick="iptalEt(${r.rezervasyonId})">İptal et</button>`
                    : "-";
                return `
                    <tr>
                        <td>${guvenli(r.rezervasyonId)}</td>
                        <td>${guvenli(r.odaNo)}</td>
                        <td>${guvenli(r.odaTipi)}</td>
                        <td>${tarihYaz(r.girisTarihi)}</td>
                        <td>${tarihYaz(r.cikisTarihi)}</td>
                        <td>${guvenli(r.kisiSayisi)}</td>
                        <td>${durumRozeti(r.durum)}</td>
                        <td>${islem}</td>
                    </tr>`;
            }).join("")
            : `<tr><td colspan="8">Henüz rezervasyonunuz yok.</td></tr>`;
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="8">${guvenli(err.message)}</td></tr>`;
    }
}

async function iptalEt(rezervasyonId) {
    if (!confirm(`${rezervasyonId} numaralı rezervasyon iptal edilsin mi?`)) return;
    mesajGizle("alertBox");
    try {
        await apiIstek(`/api/rezervasyonlar/${rezervasyonId}/iptal`, "POST");
        mesajGoster("alertBox", `${rezervasyonId} numaralı rezervasyon iptal edildi.`, "success");
        rezervasyonlariYukle();
    } catch (err) {
        mesajGoster("alertBox", err.message, "error");
    }
}
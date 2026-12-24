const API_BASE = "http://localhost:8080";

// Token ve kullanıcı bilgisi yönetimi
function getToken() {
    return localStorage.getItem("token");
}

function getRol() {
    return localStorage.getItem("rol");
}

function oturumKaydet(data) {
    if (data.token) localStorage.setItem("token", data.token);
    if (data.rol) localStorage.setItem("rol", data.rol.toUpperCase());
    if (data.kullaniciAdi) localStorage.setItem("kullaniciAdi", data.kullaniciAdi);
    if (data.adSoyad) localStorage.setItem("adSoyad", data.adSoyad);
    if (data.email) localStorage.setItem("email", data.email);
}

function cikisYap() {
    localStorage.clear();
    window.location.href = "giris.html";
}

function roleGoreYonlendir(rol) {
    const r = (rol || "").toUpperCase();
    if (r.includes("YONETICI") || r.includes("ADMIN")) {
        window.location.href = "yonetici.html";
    } else if (r.includes("RESEPSIYON")) {
        window.location.href = "resepsiyon.html";
    } else {
        window.location.href = "misafir.html";
    }
}

function mesajGoster(elementId, mesaj, tur = "error") {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.textContent = mesaj;
    el.className = `alert alert-${tur}`;
    el.style.display = "block";
}

function mesajGizle(elementId) {
    const el = document.getElementById(elementId);
    if (el) el.style.display = "none";
}

// Ortak fetch sarmalayıcı
async function apiIstek(endpoint, method = "GET", body = null) {
    const headers = { "Content-Type": "application/json" };
    const token = getToken();
    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const config = { method, headers };
    if (body) config.body = JSON.stringify(body);

    const response = await fetch(`${API_BASE}${endpoint}`, config);

    let data = null;
    const text = await response.text();
    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = { mesaj: text };
    }

    if (!response.ok) {
        let hataMesaji = (data && (data.mesaj || data.message || data.error)) || "";
        if (response.status === 400) {
            hataMesaji = hataMesaji || "Lütfen girdiğiniz bilgileri kontrol edin (400).";
        } else if (response.status === 401) {
            hataMesaji = hataMesaji || "Kullanıcı adı/şifre hatalı veya oturumunuz sona erdi (401).";
        } else if (response.status === 403) {
            hataMesaji = hataMesaji || "Bu işlem için yetkiniz bulunmuyor (403).";
        } else if (response.status === 409) {
            hataMesaji = hataMesaji || "Bu kayıt zaten mevcut veya çakışma var (409).";
        } else if (!hataMesaji) {
            hataMesaji = `Sunucu hatası (${response.status}).`;
        }
        const err = new Error(hataMesaji);
        err.status = response.status;
        throw err;
    }

    return data;
}

// Korunan sayfalar için basit yetki kontrolü
function yetkiKontrol(izinliRoller = []) {
    const token = getToken();
    const rol = (getRol() || "").toUpperCase();
    if (!token) {
        window.location.href = "giris.html";
        return false;
    }
    if (izinliRoller.length > 0 && !izinliRoller.some(r => rol.includes(r))) {
        roleGoreYonlendir(rol);
        return false;
    }
    return true;
}
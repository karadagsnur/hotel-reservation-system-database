package com.grup21.otel.service;

import com.grup21.otel.dto.*;
import com.grup21.otel.entity.Kullanici;
import com.grup21.otel.entity.Misafir;
import com.grup21.otel.repository.KullaniciRepository;
import com.grup21.otel.repository.MisafirRepository;
import com.grup21.otel.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final KullaniciRepository kullaniciRepository;
    private final MisafirRepository misafirRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(KullaniciRepository kullaniciRepository, MisafirRepository misafirRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.kullaniciRepository = kullaniciRepository;
        this.misafirRepository = misafirRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Misafir ve Kullanici birlikte kaydedilir; biri hata verirse ikisi de geri alinir
    @Transactional
    public TokenResponse kayit(KayitRequest istek) {
        if (kullaniciRepository.existsByKullaniciAdi(istek.kullaniciAdi())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu kullanici adi zaten alinmis.");
        }
        if (misafirRepository.existsByEmail(istek.email())
                || misafirRepository.existsByTcPasaport(istek.tcPasaport())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu e-posta veya kimlik numarasi kayitli.");
        }

        Misafir misafir = new Misafir();
        misafir.setAd(istek.ad());
        misafir.setSoyad(istek.soyad());
        misafir.setTcPasaport(istek.tcPasaport());
        misafir.setTelefon(istek.telefon());
        misafir.setEmail(istek.email());
        misafir.setDogumTarihi(istek.dogumTarihi());
        misafirRepository.save(misafir);

        Kullanici kullanici = new Kullanici();
        kullanici.setKullaniciAdi(istek.kullaniciAdi());
        kullanici.setSifreHash(passwordEncoder.encode(istek.sifre()));
        kullanici.setRol("misafir");
        kullanici.setMisafir(misafir);
        kullaniciRepository.save(kullanici);

        return tokenOlustur(kullanici);
    }

    public TokenResponse giris(GirisRequest istek) {
        Kullanici kullanici = kullaniciRepository.findByKullaniciAdi(istek.kullaniciAdi())
                .filter(k -> passwordEncoder.matches(istek.sifre(), k.getSifreHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Kullanici adi veya sifre hatali."));
        return tokenOlustur(kullanici);
    }

    private TokenResponse tokenOlustur(Kullanici k) {
        return new TokenResponse(jwtService.tokenUret(k.getKullaniciAdi(), k.getRol()),
                k.getKullaniciAdi(), k.getRol());
    }
}
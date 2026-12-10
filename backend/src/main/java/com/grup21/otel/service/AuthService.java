package com.grup21.otel.service;

import com.grup21.otel.dto.RegisterRequest;
import com.grup21.otel.dto.LoginRequest;
import com.grup21.otel.dto.AuthResponse;
import com.grup21.otel.entity.Misafir;
import com.grup21.otel.entity.Kullanici;
import com.grup21.otel.repository.MisafirRepository;
import com.grup21.otel.repository.KullaniciRepository;
import com.grup21.otel.security.JwtService;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private final MisafirRepository misafirRepository;
    private final KullaniciRepository kullaniciRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            MisafirRepository misafirRepository,
            KullaniciRepository kullaniciRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager) {

        this.misafirRepository = misafirRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (kullaniciRepository.existsByKullaniciAdi(request.kullaniciAdi())) {
            throw new IllegalArgumentException(
                    "Bu kullanici adi zaten kullaniliyor.");
        }

        if (misafirRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException(
                    "Bu email zaten kullaniliyor.");
        }

        if (misafirRepository.existsByTcPasaport(request.tcPasaport())) {
            throw new IllegalArgumentException(
                    "Bu TC veya pasaport numarasi zaten kayitli.");
        }

        if (request.sifre().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Sifre 72 bayttan uzun olamaz.");
        }

        Misafir misafir = new Misafir();

        misafir.setAd(request.ad());
        misafir.setSoyad(request.soyad());
        misafir.setTcPasaport(request.tcPasaport());
        misafir.setTelefon(request.telefon());
        misafir.setEmail(request.email());

        misafir = misafirRepository.save(misafir);

        Kullanici kullanici = new Kullanici();

        kullanici.setKullaniciAdi(request.kullaniciAdi());
        kullanici.setSifreHash(
                passwordEncoder.encode(request.sifre()));
        kullanici.setRol("misafir");
        kullanici.setMisafir(misafir);

        kullanici = kullaniciRepository.save(kullanici);

        String token = jwtService.uret(
                kullanici.getKullaniciAdi(),
                kullanici.getRol());

        return new AuthResponse(
                token,
                kullanici.getKullaniciAdi(),
                kullanici.getRol());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        if (request.sifre().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException(
                    "Kullanici adi veya sifre hatali.");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.kullaniciAdi(),
                        request.sifre()
                )
        );

        Kullanici kullanici = kullaniciRepository
                .findByKullaniciAdi(request.kullaniciAdi())
                .orElseThrow(() -> new BadCredentialsException(
                        "Kullanici adi veya sifre hatali."));

        String token = jwtService.uret(
                kullanici.getKullaniciAdi(),
                kullanici.getRol());

        return new AuthResponse(
                token,
                kullanici.getKullaniciAdi(),
                kullanici.getRol());
    }
}
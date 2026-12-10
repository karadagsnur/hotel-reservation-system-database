package com.grup21.otel.security;

import com.grup21.otel.entity.Kullanici;
import com.grup21.otel.repository.KullaniciRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final KullaniciRepository kullaniciRepository;

    public CustomUserDetailsService(
            KullaniciRepository kullaniciRepository) {

        this.kullaniciRepository = kullaniciRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String kullaniciAdi)
            throws UsernameNotFoundException {

        Kullanici kullanici = kullaniciRepository
                .findByKullaniciAdi(kullaniciAdi)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Kullanici bulunamadi."));

        return User.builder()
                .username(kullanici.getKullaniciAdi())
                .password(kullanici.getSifreHash())
                .roles(kullanici.getRol().toUpperCase(Locale.ROOT))
                .build();
    }
}
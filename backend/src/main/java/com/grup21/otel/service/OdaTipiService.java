package com.grup21.otel.service;

import com.grup21.otel.dto.OdaTipiRequest;
import com.grup21.otel.entity.OdaTipi;
import com.grup21.otel.repository.OdaTipiRepository;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class OdaTipiService {

    private final OdaTipiRepository repo;

    public OdaTipiService(OdaTipiRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<OdaTipi> listele() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public OdaTipi getir(Long id) {
        return repo.findById(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kayit bulunamadi: " + id));
    }

    public OdaTipi ekle(OdaTipiRequest istek) {
        return repo.save(doldur(new OdaTipi(), istek));
    }

    public OdaTipi guncelle(Long id, OdaTipiRequest istek) {
        return repo.save(doldur(getir(id), istek));
    }

    public void sil(Long id) {
        repo.delete(getir(id));
        repo.flush();
    }

    private OdaTipi doldur(OdaTipi t, OdaTipiRequest istek) {

        t.setAd(istek.ad());
        t.setKapasite(istek.kapasite());
        t.setAciklama(istek.aciklama());

        return t;
    }
}
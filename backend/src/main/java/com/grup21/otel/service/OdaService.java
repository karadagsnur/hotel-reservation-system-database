package com.grup21.otel.service;

import com.grup21.otel.dto.OdaRequest;
import com.grup21.otel.entity.Oda;
import com.grup21.otel.repository.OdaRepository;
import com.grup21.otel.repository.OdaTipiRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class OdaService {

    private final OdaRepository repo;
    private final OdaTipiRepository tipler;

    public OdaService(OdaRepository repo,
                      OdaTipiRepository tipler) {
        this.repo = repo;
        this.tipler = tipler;
    }

    @Transactional(readOnly = true)
    public List<Oda> listele() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Oda getir(Long id) {
        return repo.findById(id).orElseThrow(
            () -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Oda bulunamadi: " + id
            )
        );
    }

    public Oda ekle(OdaRequest istek) {
        return repo.save(doldur(new Oda(), istek));
    }

    public Oda guncelle(Long id, OdaRequest istek) {
        return repo.save(doldur(getir(id), istek));
    }

    public void sil(Long id) {
        repo.delete(getir(id));
        repo.flush();
    }

    private Oda doldur(Oda oda, OdaRequest istek) {

        if (!tipler.existsById(istek.odaTipiId())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Oda tipi bulunamadi: " + istek.odaTipiId()
            );
        }

        oda.setOdaNo(istek.odaNo());
        oda.setKat(istek.kat());
        oda.setOdaTipiId(istek.odaTipiId());
        oda.setDurum(istek.durum());

        return oda;
    }
}

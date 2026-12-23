package com.grup21.otel.controller;

import com.grup21.otel.dto.TemizlikRequest;
import com.grup21.otel.dto.TemizlikResponse;
import com.grup21.otel.service.TemizlikService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// /api/resepsiyon/** altinda: resepsiyon ve yonetici kullanabilir (SecurityConfig)
@RestController
@RequestMapping("/api/resepsiyon/temizlik")
public class TemizlikController {

    private final TemizlikService temizlikService;

    public TemizlikController(TemizlikService temizlikService) {
        this.temizlikService = temizlikService;
    }

    @GetMapping("/bekleyen")
    public List<TemizlikResponse> bekleyenler() {
        return temizlikService.bekleyenler();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TemizlikResponse kaydet(@Valid @RequestBody TemizlikRequest istek) {
        return temizlikService.kaydet(istek);
    }

    @PostMapping("/{id}/tamamla")
    public TemizlikResponse tamamla(@PathVariable Long id) {
        return temizlikService.tamamla(id);
    }
}

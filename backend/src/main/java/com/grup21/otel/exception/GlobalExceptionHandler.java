package com.grup21.otel.exception;

import com.grup21.otel.dto.HataResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.sql.SQLException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 1) Formdaki hatali alanlar -> 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<HataResponse> gecersizAlan(MethodArgumentNotValidException e) {
        String mesaj = e.getBindingResult().getFieldErrors().stream()
                .map(h -> h.getField() + ": " + h.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return cevap(HttpStatus.BAD_REQUEST, mesaj);
    }

    // 2) Bozuk JSON veya yanlis tarih bicimi -> 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<HataResponse> okunamayanIstek(HttpMessageNotReadableException e) {
        return cevap(HttpStatus.BAD_REQUEST,
                "Istek okunamadi. Alanlari ve tarih bicimini (yyyy-aa-gg) kontrol edin.");
    }
        // 2b) Adresteki parametre yanlis turde (ornegin tarih yerine "abc") -> 400
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<HataResponse> yanlisParametre(MethodArgumentTypeMismatchException e) {
        return cevap(HttpStatus.BAD_REQUEST, e.getName() + " icin gecersiz deger: " + e.getValue());
    }

    // 3) Servislerin bilerek firlattigi hatalar (ornegin 409 "kullanici adi alinmis")
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<HataResponse> durumluHata(ResponseStatusException e) {
        return cevap(e.getStatusCode(), e.getReason());
    }

    // 4) Rolu yetmeyen kullanici -> 403
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<HataResponse> yetkisiz(AccessDeniedException e) {
        return cevap(HttpStatus.FORBIDDEN, "Bu islem icin yetkiniz yok.");
    }

    // 5) Geri kalan her sey
    @ExceptionHandler(Exception.class)
    public ResponseEntity<HataResponse> genel(Exception e) {
        String triggerMesaji = triggerMesajiniBul(e);
        if (triggerMesaji != null) {
            return cevap(HttpStatus.CONFLICT, triggerMesaji);
        }
        if (e instanceof DataIntegrityViolationException) {
            return cevap(HttpStatus.CONFLICT, "Kayit veritabani kurallarina uymuyor.");
        }
        if (e instanceof ErrorResponse hata) {
            return cevap(hata.getStatusCode(), hata.getBody().getDetail());
        }
        log.error("Beklenmeyen hata", e);
        return cevap(HttpStatus.INTERNAL_SERVER_ERROR, "Beklenmeyen bir hata olustu.");
    }

    // Trigger'lar SIGNAL SQLSTATE '45000' ile hata firlatir.
    // Bu hata baska hatalarin icine sarili gelir; zinciri tek tek acip ariyoruz.
    private String triggerMesajiniBul(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SQLException sql && "45000".equals(sql.getSQLState())) {
                return sql.getMessage();
            }
        }
        return null;
    }

    private ResponseEntity<HataResponse> cevap(HttpStatusCode durum, String mesaj) {
        if (mesaj == null || mesaj.isBlank()) {
            mesaj = "Istek islenemedi.";
        }
        return ResponseEntity.status(durum).body(new HataResponse(durum.value(), mesaj));
    }
}
package com.grup21.otel.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> dogrulama(
            MethodArgumentNotValidException e) {

        String mesaj = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return cevap(HttpStatus.BAD_REQUEST, mesaj);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> gecersizIslem(
            IllegalArgumentException e) {

        return cevap(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> durum(
            ResponseStatusException e) {

        return cevap(e.getStatusCode(), e.getReason());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> giris(
            AuthenticationException e) {

        return cevap(
                HttpStatus.UNAUTHORIZED,
                "Kullanici adi veya sifre hatali");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> butunluk(
            DataIntegrityViolationException e) {

        return cevap(
                HttpStatus.CONFLICT,
                "Ayni kayit var veya bu kayda bagli veriler var");
    }

    private ResponseEntity<Map<String, Object>> cevap(
            HttpStatusCode kod, String mesaj) {

        Map<String, Object> govde = new LinkedHashMap<>();

        govde.put("zaman", LocalDateTime.now().toString());
        govde.put("durum", kod.value());
        govde.put("mesaj", mesaj);

        return ResponseEntity.status(kod).body(govde);
    }
}
package com.northstars.eventcatalog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. VALIDATION HATALARINI YAKALA (Örn: Boş başlık, negatif fiyat)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        // Hata veren her alanı (field) ve mesajını listeye ekle
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        // Kullanıcıya 400 (Bad Request) koduyla temiz listeyi dön
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    // 2. BEKLENMEYEN HATALARI YAKALA (Örn: Veritabanı koptu, NullPointerException)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralErrors(Exception ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Beklenmeyen bir hata oluştu.");
        errorResponse.put("details", ex.getMessage());

        // Kullanıcıya 500 (Internal Server Error) dön
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
    // 3. BULUNAMADI HATALARINI YAKALA (404 Not Found)
    // EventNotFoundException fırlatıldığında burası çalışacak
    @ExceptionHandler(EventNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(EventNotFoundException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Kayıt Bulunamadı");
        errorResponse.put("message", ex.getMessage());

        // Kullanıcıya 404 dönüyoruz
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }
    // 4. YETKİSİZ ERİŞİM HATASI (403 Forbidden)
    @ExceptionHandler(com.northstars.eventcatalog.exception.UnauthorizedException.class)
    public ResponseEntity<Map<String, String>> handleUnauthorized(com.northstars.eventcatalog.exception.UnauthorizedException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Erişim Reddedildi");
        errorResponse.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }
}
package com.eventhub.backend.exception;

import com.eventhub.backend.dto.HataResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(KaynakBulunamadiException.class)
    public ResponseEntity<HataResponse> kaynakBulunamadi(KaynakBulunamadiException ex) {
        return cevapOlustur(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }
    @ExceptionHandler(CakismaException.class)
    public ResponseEntity<HataResponse> cakisma(CakismaException ex) {
        return cevapOlustur(HttpStatus.CONFLICT, ex.getMessage(), null);
    }
    @ExceptionHandler(IsKuraliException.class)
    public ResponseEntity<HataResponse> isKuraliIhlali(IsKuraliException ex) {
        return cevapOlustur(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<HataResponse> dogrulamaHatasi(MethodArgumentNotValidException ex) {
        Map<String, String> detaylar = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(hata -> detaylar.put(hata.getField(), hata.getDefaultMessage()));
        return cevapOlustur(HttpStatus.BAD_REQUEST, "Doğrulama hatası", detaylar);
    }

    private ResponseEntity<HataResponse> cevapOlustur(
            HttpStatus durum, String mesaj, Map<String, String> detaylar) {
        return ResponseEntity
                .status(durum)
                .body(new HataResponse(durum.value(), mesaj, detaylar, Instant.now()));
    }
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<HataResponse> eszamanliCakisma(ObjectOptimisticLockingFailureException ex) {
        return cevapOlustur(HttpStatus.CONFLICT,
                "Aynı anda başka bir işlem yapıldı, lütfen tekrar deneyin.", null);
    }

    @ExceptionHandler(GecersizKimlikException.class)
    public ResponseEntity<HataResponse> gecersizKimlik(GecersizKimlikException ex) {
        return cevapOlustur(HttpStatus.UNAUTHORIZED, ex.getMessage(), null);
    }

    @ExceptionHandler(YetkisizIslemException.class)
    public ResponseEntity<HataResponse> yetkisiz(YetkisizIslemException ex) {
        return cevapOlustur(HttpStatus.FORBIDDEN, ex.getMessage(), null);
    }
}
package com.eventhub.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class EtkinlikRequest {



    @NotBlank(message = "Etkinlik başlığı boş olamaz.")
    private String title;

    private String description;

    @NotNull(message = "Başlangıç tarihi zorunludur.")
    @Future(message = "Etkinlik başlangıç tarihi gelecekte olmalıdır.")
    private Instant startDate;

    @NotNull(message = "Bitiş tarihi zorunludur.")
    @Future(message = "Etkinlik bitiş tarihi gelecekte olmalıdır.")
    private Instant endDate;

    @NotNull(message = "Kapasite zorunludur.")
    @Positive(message = "Kapasite sıfırdan büyük olmalıdır.")
    private Integer capacity;

    @NotNull(message = "Kategori ID zorunludur.")
    @Positive(message = "Kategori ID pozitif olmalıdır.")
    private Long kategoriId;

    @NotNull(message = "Mekan ID zorunludur.")
    @Positive(message = "Mekan ID pozitif olmalıdır.")
    private Long mekanId;

    @NotNull(message = "Organizatör ID zorunludur.")
    @Positive(message = "Organizatör ID pozitif olmalıdır.")
    private Long organizatorId;

    @NotNull(message = "Fiyat zorunludur.")
    @PositiveOrZero(message = "Fiyat negatif olamaz.")
    private BigDecimal price;

    @AssertTrue(message = "Bitiş tarihi başlangıç tarihinden sonra olmalıdır.")
    public boolean isTarihAraligiGecerli() {
        if (startDate == null || endDate == null) {
            return true; // null kontrolünü @NotNull yapıyor
        }
        return endDate.isAfter(startDate);
    }
}
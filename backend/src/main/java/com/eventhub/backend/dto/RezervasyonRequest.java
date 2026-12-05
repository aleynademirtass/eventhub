package com.eventhub.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RezervasyonRequest {



    @NotNull(message = "Etkinlik ID zorunludur.")
    @Positive
    private Long etkinlikId;

    @NotNull(message = "Bilet adedi zorunludur.")
    @Positive(message = "Bilet adedi sıfırdan büyük olmalıdır.")
    @Max(value = 10, message = "Tek seferde en fazla 10 bilet alınabilir.")
    private Integer adet;
}
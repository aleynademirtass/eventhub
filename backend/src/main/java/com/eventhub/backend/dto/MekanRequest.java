package com.eventhub.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MekanRequest {

    @NotBlank(message = "Mekan adı boş olamaz.")
    @Size(max = 150, message = "Mekan adı en fazla 150 karakter olabilir.")
    private String name;

    @NotBlank(message = "Şehir boş olamaz.")
    @Size(max = 100, message = "Şehir en fazla 100 karakter olabilir.")
    private String city;

    @NotBlank(message = "Adres boş olamaz.")
    @Size(max = 255, message = "Adres en fazla 255 karakter olabilir.")
    private String address;

    @NotNull(message = "Kapasite zorunludur.")
    @Positive(message = "Kapasite sıfırdan büyük olmalıdır.")
    private Integer capacity;
}
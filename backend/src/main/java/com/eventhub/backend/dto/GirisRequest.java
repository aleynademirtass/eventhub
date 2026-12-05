package com.eventhub.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GirisRequest {

    @NotBlank(message = "E-posta zorunludur.")
    private String email;

    @NotBlank(message = "Şifre zorunludur.")
    private String password;
}
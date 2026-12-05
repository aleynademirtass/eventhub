package com.eventhub.backend.dto;

import com.eventhub.backend.entity.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KayitRequest {

    @NotBlank(message = "E-posta zorunludur.")
    @Email(message = "Geçerli bir e-posta giriniz.")
    private String email;

    // BCrypt en fazla 72 byte işler, o yüzden üst sınır
    @NotBlank(message = "Şifre zorunludur.")
    @Size(min = 8, max = 72, message = "Şifre 8-72 karakter olmalıdır.")
    private String password;

    @NotBlank(message = "Ad soyad zorunludur.")
    @Size(max = 150, message = "Ad soyad en fazla 150 karakter olabilir.")
    private String fullName;

    // Boş bırakılırsa KULLANICI olur. ADMIN ile kayıt olunamaz.
    private Rol rol;
}
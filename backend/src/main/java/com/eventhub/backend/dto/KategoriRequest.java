package com.eventhub.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KategoriRequest {

    @NotBlank(message = "Kategori adı boş olamaz.")
    @Size(max = 100, message = "Kategori adı en fazla 100 karakter olabilir.")
    private String name;
}
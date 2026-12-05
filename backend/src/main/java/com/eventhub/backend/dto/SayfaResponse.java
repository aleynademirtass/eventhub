package com.eventhub.backend.dto;

import java.util.List;

public record SayfaResponse<T>(
        List<T> icerik,
        int sayfa,
        int boyut,
        long toplamKayit,
        int toplamSayfa
) {
}
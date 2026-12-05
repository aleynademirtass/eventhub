export function hataMesaji(error) {
    const veri = error.response?.data;
    if (!veri) return "Sunucuya ulaşılamadı. Backend çalışıyor mu?";
    if (veri.detaylar) return Object.values(veri.detaylar).join(" ");
    return veri.mesaj || "Bir hata oluştu.";
}
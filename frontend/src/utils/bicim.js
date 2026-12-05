export const tarih = (iso) =>
  new Date(iso).toLocaleString("tr-TR", { dateStyle: "long", timeStyle: "short" });

export const para = (tutar) =>
  new Intl.NumberFormat("tr-TR", { style: "currency", currency: "TRY" }).format(tutar);
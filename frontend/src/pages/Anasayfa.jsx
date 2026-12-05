import { useEffect, useState } from "react";
import api from "../api/axios";
import { hataMesaji } from "../api/hata";
import EtkinlikKarti from "../components/EtkinlikKarti";

const BOS_FORM = { q: "", sehir: "", kategoriId: "" };

export default function Anasayfa() {
  const [kategoriler, setKategoriler] = useState([]);
  const [form, setForm] = useState(BOS_FORM);     // inputlarda yazılan
  const [filtre, setFiltre] = useState(BOS_FORM); // uygulanan filtre
  const [sayfa, setSayfa] = useState(0);
  const [sonuc, setSonuc] = useState(null);
  const [yukleniyor, setYukleniyor] = useState(true);
  const [hata, setHata] = useState("");

  // Kategoriler: sayfa açılırken bir kere
  useEffect(() => {
    api.get("/kategoriler")
      .then(({ data }) => setKategoriler(data))
      .catch(() => {});
  }, []);

  // Etkinlikler: filtre ya da sayfa değişince yeniden çek
  useEffect(() => {
    let iptal = false;
    setYukleniyor(true);
    setHata("");

    const params = { durum: "YAYINDA", sayfa, boyut: 6 };
    if (filtre.q.trim()) params.q = filtre.q.trim();
    if (filtre.sehir.trim()) params.sehir = filtre.sehir.trim();
    if (filtre.kategoriId) params.kategoriId = filtre.kategoriId;

    api.get("/etkinlikler", { params })
      .then(({ data }) => { if (!iptal) setSonuc(data); })
      .catch((err) => { if (!iptal) setHata(hataMesaji(err)); })
      .finally(() => { if (!iptal) setYukleniyor(false); });

    return () => { iptal = true; };
  }, [filtre, sayfa]);

  const degistir = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const ara = (e) => {
    e.preventDefault();
    setSayfa(0);
    setFiltre(form);
  };

  const temizle = () => {
    setForm(BOS_FORM);
    setFiltre(BOS_FORM);
    setSayfa(0);
  };

  return (
    <div>
      <h2>Etkinlikler</h2>

      <form className="kart filtre-formu" onSubmit={ara}>
        <input name="q" placeholder="Etkinlik ara..." value={form.q} onChange={degistir} />
        <input name="sehir" placeholder="Şehir" value={form.sehir} onChange={degistir} />
        <select name="kategoriId" value={form.kategoriId} onChange={degistir}>
          <option value="">Tüm kategoriler</option>
          {kategoriler.map((k) => (
            <option key={k.id} value={k.id}>{k.name}</option>
          ))}
        </select>
        <button className="btn">Ara</button>
        <button type="button" className="btn-ikincil" onClick={temizle}>Temizle</button>
      </form>

      {hata && <p className="hata">{hata}</p>}
      {yukleniyor && <p className="soluk">Yükleniyor...</p>}

      {!yukleniyor && sonuc && sonuc.icerik.length === 0 && (
        <p className="soluk">Etkinlik bulunamadı.</p>
      )}

      {sonuc && (
        <div className="etkinlik-izgara">
          {sonuc.icerik.map((e) => (
            <EtkinlikKarti key={e.id} etkinlik={e} />
          ))}
        </div>
      )}

      {sonuc && sonuc.toplamSayfa > 1 && (
        <div className="sayfalama">
          <button className="btn-ikincil" disabled={sayfa === 0} onClick={() => setSayfa(sayfa - 1)}>
            Önceki
          </button>
          <span>Sayfa {sonuc.sayfa + 1} / {sonuc.toplamSayfa}</span>
          <button
            className="btn-ikincil"
            disabled={sayfa + 1 >= sonuc.toplamSayfa}
            onClick={() => setSayfa(sayfa + 1)}
          >
            Sonraki
          </button>
        </div>
      )}
    </div>
  );
}
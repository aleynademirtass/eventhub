import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import api from "../api/axios";
import { hataMesaji } from "../api/hata";
import { useAuth } from "../context/AuthContext";
import { para, tarih } from "../utils/bicim";

export default function EtkinlikDetay() {
  const { id } = useParams();
  const { kullanici } = useAuth();
  const navigate = useNavigate();

  const [etkinlik, setEtkinlik] = useState(null);
  const [adet, setAdet] = useState(1);
  const [yukleniyor, setYukleniyor] = useState(true);
  const [hata, setHata] = useState("");
  const [bilgi, setBilgi] = useState("");
  const [islemde, setIslemde] = useState(false);

  useEffect(() => {
    let iptal = false;
    setYukleniyor(true);
    setHata("");

    api.get(`/etkinlikler/${id}`)
      .then(({ data }) => { if (!iptal) setEtkinlik(data); })
      .catch((err) => { if (!iptal) setHata(hataMesaji(err)); })
      .finally(() => { if (!iptal) setYukleniyor(false); });

    return () => { iptal = true; };
  }, [id]);

  const yenile = () =>
    api.get(`/etkinlikler/${id}`).then(({ data }) => setEtkinlik(data)).catch(() => {});

  const rezervasyonYap = async () => {
    if (!kullanici) {
      navigate("/giris");
      return;
    }
    setHata("");
    setBilgi("");
    setIslemde(true);
    try {
      await api.post("/rezervasyonlar", { etkinlikId: etkinlik.id, adet });
      setBilgi("Rezervasyonun oluşturuldu! Rezervasyonlarım sayfasından görebilirsin.");
      setAdet(1);
    } catch (err) {
      setHata(hataMesaji(err));
    } finally {
      await yenile(); // kalan bilet sayısı güncel görünsün
      setIslemde(false);
    }
  };

  if (yukleniyor) return <p className="soluk">Yükleniyor...</p>;
  if (!etkinlik) return <p className="hata">{hata || "Etkinlik bulunamadı."}</p>;

  const yayinda = etkinlik.durum === "YAYINDA";
  const kalan = etkinlik.availableTickets;
  const secenekler = Array.from({ length: Math.min(10, kalan) }, (_, i) => i + 1);

  return (
    <div>
      <Link to="/" className="geri">← Etkinliklere dön</Link>

      <div className="kart detay">
        <span className="etiket">{etkinlik.kategoriAdi}</span>
        <h2>{etkinlik.title}</h2>
        <p className="soluk">{etkinlik.mekanAdi}, {etkinlik.mekanSehri}</p>
        <p>{tarih(etkinlik.startDate)} – {tarih(etkinlik.endDate)}</p>
        {etkinlik.description && <p>{etkinlik.description}</p>}
        <p className="soluk">Organizatör: {etkinlik.organizatorAdi}</p>

        <div className="bilet-kutusu">
          <div>
            <strong className="fiyat">{para(etkinlik.price)}</strong>
            <span className="soluk"> / bilet</span>
            <p className={kalan === 0 ? "tukendi" : "soluk"}>
              {kalan === 0 ? "Biletler tükendi" : `${kalan} bilet kaldı`}
            </p>
          </div>

          {!yayinda && <p className="soluk">Bu etkinlik için bilet satışı açık değil ({etkinlik.durum}).</p>}

          {yayinda && kalan > 0 && (
            <div className="bilet-formu">
              <label>Bilet adedi</label>
              <select value={adet} onChange={(e) => setAdet(Number(e.target.value))}>
                {secenekler.map((n) => (
                  <option key={n} value={n}>{n}</option>
                ))}
              </select>
              <p>Toplam: <strong>{para(etkinlik.price * adet)}</strong></p>
              <button className="btn" onClick={rezervasyonYap} disabled={islemde}>
                {islemde ? "İşleniyor..." : kullanici ? "Bilet Al" : "Bilet almak için giriş yap"}
              </button>
            </div>
          )}
        </div>

        {hata && <p className="hata">{hata}</p>}
        {bilgi && <p className="basari">{bilgi}</p>}
      </div>
    </div>
  );
}
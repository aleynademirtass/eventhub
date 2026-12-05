import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../api/axios";
import { hataMesaji } from "../api/hata";
import { para, tarih } from "../utils/bicim";

export default function Rezervasyonlarim() {
  const [liste, setListe] = useState([]);
  const [yukleniyor, setYukleniyor] = useState(true);
  const [hata, setHata] = useState("");

  useEffect(() => {
    api.get("/rezervasyonlar")
      .then(({ data }) => setListe(data))
      .catch((err) => setHata(hataMesaji(err)))
      .finally(() => setYukleniyor(false));
  }, []);

  const iptalEt = async (id) => {
    if (!window.confirm("Bu rezervasyonu iptal etmek istiyor musun?")) return;
    setHata("");
    try {
      const { data } = await api.patch(`/rezervasyonlar/${id}/iptal`);
      setListe(liste.map((r) => (r.id === id ? data : r)));
    } catch (err) {
      setHata(hataMesaji(err));
    }
  };

  return (
    <div>
      <h2>Rezervasyonlarım</h2>

      {hata && <p className="hata">{hata}</p>}
      {yukleniyor && <p className="soluk">Yükleniyor...</p>}
      {!yukleniyor && liste.length === 0 && (
        <p className="soluk">Henüz rezervasyonun yok. <Link to="/">Etkinliklere göz at</Link></p>
      )}

      <div className="rezervasyon-listesi">
        {liste.map((r) => (
          <div key={r.id} className="kart rezervasyon">
            <div>
              <h3><Link to={`/etkinlikler/${r.etkinlikId}`}>{r.etkinlikBasligi}</Link></h3>
              <p className="soluk">{r.adet} bilet · {para(r.toplamTutar)}</p>
              <p className="soluk">Oluşturulma: {tarih(r.createdAt)}</p>
            </div>
            <div className="rezervasyon-sag">
              <span className={r.durum === "AKTIF" ? "rozet aktif" : "rozet iptal"}>
                {r.durum === "AKTIF" ? "Aktif" : "İptal edildi"}
              </span>
              {r.durum === "AKTIF" && (
                <button className="btn-ikincil" onClick={() => iptalEt(r.id)}>İptal Et</button>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
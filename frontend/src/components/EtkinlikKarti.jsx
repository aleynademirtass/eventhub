import { Link } from "react-router-dom";
import { para, tarih } from "../utils/bicim";

export default function EtkinlikKarti({ etkinlik }) {
  const tukendi = etkinlik.availableTickets === 0;

  return (
    <Link to={`/etkinlikler/${etkinlik.id}`} className="kart-link">
      <article className="kart etkinlik-karti">
        <span className="etiket">{etkinlik.kategoriAdi}</span>
        <h3>{etkinlik.title}</h3>
        <p className="soluk">{etkinlik.mekanAdi}, {etkinlik.mekanSehri}</p>
        <p className="soluk">{tarih(etkinlik.startDate)}</p>
        <div className="kart-alt">
          <strong>{para(etkinlik.price)}</strong>
          <span className={tukendi ? "tukendi" : "soluk"}>
            {tukendi ? "Tükendi" : `${etkinlik.availableTickets} bilet kaldı`}
          </span>
        </div>
      </article>
    </Link>
  );
}
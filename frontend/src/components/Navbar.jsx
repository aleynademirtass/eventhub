import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Navbar() {
  const { kullanici, cikisYap } = useAuth();
  const navigate = useNavigate();

  const cikis = () => {
    cikisYap();
    navigate("/");
  };

  const organizator = kullanici && ["ORGANIZATOR", "ADMIN"].includes(kullanici.rol);

  return (
    <nav className="navbar">
      <Link to="/" className="logo">EventHub</Link>
      <div className="nav-linkler">
        <Link to="/">Etkinlikler</Link>
        {kullanici && <Link to="/rezervasyonlarim">Rezervasyonlarım</Link>}
        {organizator && <Link to="/panel">Panel</Link>}
        {kullanici ? (
          <>
            <span className="kullanici-adi">{kullanici.fullName}</span>
            <button onClick={cikis} className="btn-ikincil">Çıkış</button>
          </>
        ) : (
          <>
            <Link to="/giris">Giriş</Link>
            <Link to="/kayit" className="btn">Kayıt Ol</Link>
          </>
        )}
      </div>
    </nav>
  );
}
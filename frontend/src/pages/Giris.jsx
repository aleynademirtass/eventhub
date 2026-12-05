import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { hataMesaji } from "../api/hata";

export default function Giris() {
    const { girisYap } = useAuth();
    const navigate = useNavigate();
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [hata, setHata] = useState("");
    const [yukleniyor, setYukleniyor] = useState(false);

    const gonder = async (e) => {
        e.preventDefault();
        setHata("");
        setYukleniyor(true);
        try {
            await girisYap(email, password);
            navigate("/");
        } catch (err) {
            setHata(hataMesaji(err));
        } finally {
            setYukleniyor(false);
        }
    };

    return (
        <div className="kart form-kart">
            <h2>Giriş Yap</h2>
            <form onSubmit={gonder}>
                <label>E-posta</label>
                <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />

                <label>Şifre</label>
                <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />

                {hata && <p className="hata">{hata}</p>}

                <button className="btn" disabled={yukleniyor}>
                    {yukleniyor ? "Giriş yapılıyor..." : "Giriş Yap"}
                </button>
            </form>
            <p>Hesabın yok mu? <Link to="/kayit">Kayıt ol</Link></p>
        </div>
    );
}
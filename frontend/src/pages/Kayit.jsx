import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { hataMesaji } from "../api/hata";

export default function Kayit() {
    const { kayitOl } = useAuth();
    const navigate = useNavigate();
    const [form, setForm] = useState({ fullName: "", email: "", password: "", rol: "KULLANICI" });
    const [hata, setHata] = useState("");
    const [yukleniyor, setYukleniyor] = useState(false);

    const degistir = (e) => setForm({ ...form, [e.target.name]: e.target.value });

    const gonder = async (e) => {
        e.preventDefault();
        setHata("");
        setYukleniyor(true);
        try {
            await kayitOl(form);
            navigate("/");
        } catch (err) {
            setHata(hataMesaji(err));
        } finally {
            setYukleniyor(false);
        }
    };

    return (
        <div className="kart form-kart">
            <h2>Kayıt Ol</h2>
            <form onSubmit={gonder}>
                <label>Ad Soyad</label>
                <input name="fullName" value={form.fullName} onChange={degistir} required />

                <label>E-posta</label>
                <input name="email" type="email" value={form.email} onChange={degistir} required />

                <label>Şifre (en az 8 karakter)</label>
                <input name="password" type="password" value={form.password} onChange={degistir} required />

                <label>Hesap türü</label>
                <select name="rol" value={form.rol} onChange={degistir}>
                    <option value="KULLANICI">Bilet almak istiyorum</option>
                    <option value="ORGANIZATOR">Etkinlik düzenlemek istiyorum</option>
                </select>

                {hata && <p className="hata">{hata}</p>}

                <button className="btn" disabled={yukleniyor}>
                    {yukleniyor ? "Kaydediliyor..." : "Kayıt Ol"}
                </button>
            </form>
            <p>Zaten hesabın var mı? <Link to="/giris">Giriş yap</Link></p>
        </div>
    );
}
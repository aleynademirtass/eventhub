import { createContext, useContext, useState } from "react";
import api from "../api/axios";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [kullanici, setKullanici] = useState(() => {
        try {
            const kayitli = localStorage.getItem("kullanici");
            return kayitli ? JSON.parse(kayitli) : null;
        } catch {
            return null;
        }
    });

    const oturumAc = (authResponse) => {
        const { token, ...bilgi } = authResponse;
        localStorage.setItem("token", token);
        localStorage.setItem("kullanici", JSON.stringify(bilgi));
        setKullanici(bilgi);
    };

    const girisYap = async (email, password) => {
        const { data } = await api.post("/auth/giris", { email, password });
        oturumAc(data);
    };

    const kayitOl = async (form) => {
        const { data } = await api.post("/auth/kayit", form);
        oturumAc(data);
    };

    const cikisYap = () => {
        localStorage.removeItem("token");
        localStorage.removeItem("kullanici");
        setKullanici(null);
    };

    return (
        <AuthContext.Provider value={{ kullanici, girisYap, kayitOl, cikisYap }}>
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    return useContext(AuthContext);
}
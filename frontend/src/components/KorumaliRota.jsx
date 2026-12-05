import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function KorumaliRota({ children, roller }) {
    const { kullanici } = useAuth();

    if (!kullanici) {
        return <Navigate to="/giris" replace />;
    }
    if (roller && !roller.includes(kullanici.rol)) {
        return <Navigate to="/" replace />;
    }
    return children;
}
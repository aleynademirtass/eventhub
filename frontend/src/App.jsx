import { Route, Routes } from "react-router-dom";
import Navbar from "./components/Navbar";
import KorumaliRota from "./components/KorumaliRota";
import Anasayfa from "./pages/Anasayfa";
import EtkinlikDetay from "./pages/EtkinlikDetay";
import Giris from "./pages/Giris";
import Kayit from "./pages/Kayit";
import Rezervasyonlarim from "./pages/Rezervasyonlarim";

export default function App() {
  return (
    <>
      <Navbar />
      <main className="icerik">
        <Routes>
          <Route path="/" element={<Anasayfa />} />
          <Route path="/etkinlikler/:id" element={<EtkinlikDetay />} />
          <Route path="/giris" element={<Giris />} />
          <Route path="/kayit" element={<Kayit />} />
          <Route
            path="/rezervasyonlarim"
            element={
              <KorumaliRota>
                <Rezervasyonlarim />
              </KorumaliRota>
            }
          />
        </Routes>
      </main>
    </>
  );
}
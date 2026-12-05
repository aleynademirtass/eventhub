package com.eventhub.backend.service;

import com.eventhub.backend.dto.AuthResponse;
import com.eventhub.backend.dto.GirisRequest;
import com.eventhub.backend.dto.KayitRequest;
import com.eventhub.backend.entity.Kullanici;
import com.eventhub.backend.entity.Rol;
import com.eventhub.backend.exception.CakismaException;
import com.eventhub.backend.exception.GecersizKimlikException;
import com.eventhub.backend.exception.IsKuraliException;
import com.eventhub.backend.repository.KullaniciRepository;
import com.eventhub.backend.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final KullaniciRepository kullaniciRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(KullaniciRepository kullaniciRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.kullaniciRepository = kullaniciRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse kayit(KayitRequest request) {
        if (request.getRol() == Rol.ADMIN) {
            throw new IsKuraliException("Bu rol ile kayıt olunamaz.");
        }

        String email = request.getEmail().trim().toLowerCase();

        if (kullaniciRepository.existsByEmail(email)) {
            throw new CakismaException("Bu e-posta ile kayıtlı bir kullanıcı zaten var.");
        }

        Kullanici kullanici = new Kullanici();
        kullanici.setEmail(email);
        kullanici.setFullName(request.getFullName().trim());
        kullanici.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        kullanici.setRol(request.getRol() == null ? Rol.KULLANICI : request.getRol());

        Kullanici kaydedilen = kullaniciRepository.save(kullanici);
        return authResponse(kaydedilen);
    }

    @Transactional(readOnly = true)
    public AuthResponse giris(GirisRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        // E-posta yok da, şifre yanlış da AYNI mesajı verir:
        // saldırgan hangi e-postaların kayıtlı olduğunu öğrenemesin
        Kullanici kullanici = kullaniciRepository.findByEmail(email)
                .orElseThrow(() -> new GecersizKimlikException("E-posta veya şifre hatalı."));

        if (!passwordEncoder.matches(request.getPassword(), kullanici.getPasswordHash())) {
            throw new GecersizKimlikException("E-posta veya şifre hatalı.");
        }

        return authResponse(kullanici);
    }

    private AuthResponse authResponse(Kullanici k) {
        return new AuthResponse(jwtService.tokenUret(k), "Bearer",
                k.getId(), k.getEmail(), k.getFullName(), k.getRol());
    }
}
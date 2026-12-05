package com.eventhub.backend.security;

import com.eventhub.backend.entity.Kullanici;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key;
    private final long sureMs;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") long sureMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.sureMs = sureMs;
    }

    public String tokenUret(Kullanici kullanici) {
        Date simdi = new Date();
        return Jwts.builder()
                .subject(String.valueOf(kullanici.getId()))
                .claim("email", kullanici.getEmail())
                .claim("rol", kullanici.getRol().name())
                .issuedAt(simdi)
                .expiration(new Date(simdi.getTime() + sureMs))
                .signWith(key)
                .compact();
    }

    // İmza ya da süre geçersizse JwtException fırlatır
    public Claims tokenCoz(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
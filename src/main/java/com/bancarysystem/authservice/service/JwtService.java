package com.bancarysystem.authservice.service;

import com.bancarysystem.authservice.config.JwtProperties;
import com.bancarysystem.authservice.document.UserDocument;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

  private final JwtProperties jwtProperties;

  // Genera access token
  public String generateToken(UserDocument user) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("roles", user.getRoles());
    claims.put("email", user.getEmail());

    return Jwts.builder()
            .claims(claims)
            .subject(user.getUsername())
            .issuedAt(new Date())
            .expiration(new Date(
                    System.currentTimeMillis()
                            + jwtProperties.getExpiration()))
            .signWith(getSigningKey())
            .compact();
  }

  // Genera refresh token
  public String generateRefreshToken(UserDocument user) {
    return Jwts.builder()
            .subject(user.getUsername())
            .issuedAt(new Date())
            .expiration(new Date(
                    System.currentTimeMillis()
                            + jwtProperties.getRefreshExpiration()))
            .signWith(getSigningKey())
            .compact();
  }

  // Extrae el username del token
  public String extractUsername(String token) {
    return extractClaims(token).getSubject();
  }

  // Valida el token
  public boolean isTokenValid(String token) {
    try {
      Claims claims = extractClaims(token);
      return !claims.getExpiration().before(new Date());
    } catch (Exception e) {
      log.error("Token inválido: {}", e.getMessage());
      return false;
    }
  }

  public Claims extractClaims(String token) {
    return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
  }

  private SecretKey getSigningKey() {
    byte[] keyBytes = jwtProperties.getSecret()
            .getBytes(StandardCharsets.UTF_8);
    return Keys.hmacShaKeyFor(keyBytes);
  }
}
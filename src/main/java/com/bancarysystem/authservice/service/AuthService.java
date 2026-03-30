package com.bancarysystem.authservice.service;

import com.bancarysystem.authservice.document.UserDocument;
import com.bancarysystem.authservice.model.AuthResponse;
import com.bancarysystem.authservice.model.LoginRequest;
import com.bancarysystem.authservice.model.RegisterRequest;
import com.bancarysystem.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepository;
  private final JwtService jwtService;
  private final PasswordEncoder passwordEncoder;

  public Mono<AuthResponse> register(RegisterRequest request) {
    return userRepository.existsByUsername(request.getUsername())
            .flatMap(existsUsername -> {
              if (existsUsername) {
                return Mono.error(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Username ya existe: " + request.getUsername()));
              }
              return userRepository.existsByEmail(request.getEmail());
            })
            .flatMap(existsEmail -> {
              if (existsEmail) {
                return Mono.error(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email ya existe: " + request.getEmail()));
              }
              UserDocument user = UserDocument.builder()
                      .username(request.getUsername())
                      .email(request.getEmail())
                      .password(passwordEncoder.encode(
                              request.getPassword()))
                      .build();
              return userRepository.save(user);
            })
            .map(user -> AuthResponse.builder()
                    .accessToken(jwtService.generateToken(user))
                    .refreshToken(jwtService.generateRefreshToken(user))
                    .tokenType("Bearer")
                    .expiresIn(jwtService
                            .extractClaims(jwtService.generateToken(user))
                            .getExpiration().getTime())
                    .username(user.getUsername())
                    .roles(user.getRoles())
                    .build());
  }

  public Mono<AuthResponse> login(LoginRequest request) {
    return userRepository.findByUsername(request.getUsername())
            .switchIfEmpty(Mono.error(new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales inválidas")))
            .flatMap(user -> {
              if (!user.isEnabled()) {
                return Mono.error(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuario deshabilitado"));
              }
              if (!passwordEncoder.matches(
                      request.getPassword(), user.getPassword())) {
                return Mono.error(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Credenciales inválidas"));
              }
              return Mono.just(AuthResponse.builder()
                      .accessToken(jwtService.generateToken(user))
                      .refreshToken(
                              jwtService.generateRefreshToken(user))
                      .tokenType("Bearer")
                      .expiresIn(86400000L)
                      .username(user.getUsername())
                      .roles(user.getRoles())
                      .build());
            });
  }

  public Mono<Boolean> validateToken(String token) {
    return Mono.just(jwtService.isTokenValid(token));
  }
}
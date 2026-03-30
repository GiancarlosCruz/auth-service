package com.bancarysystem.authservice.controller;

import com.bancarysystem.authservice.model.AuthResponse;
import com.bancarysystem.authservice.model.LoginRequest;
import com.bancarysystem.authservice.model.RegisterRequest;
import com.bancarysystem.authservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public Mono<AuthResponse> register(
          @Valid @RequestBody RegisterRequest request) {
    return authService.register(request);
  }

  @PostMapping("/login")
  public Mono<AuthResponse> login(
          @Valid @RequestBody LoginRequest request) {
    return authService.login(request);
  }

  @GetMapping("/validate")
  public Mono<ResponseEntity<Boolean>> validate(
          @RequestHeader("Authorization") String authHeader) {
    String token = authHeader.replace("Bearer ", "");
    return authService.validateToken(token)
            .map(ResponseEntity::ok);
  }
}
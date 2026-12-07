package com.diagnostiqai.controller;

import com.diagnostiqai.dto.LoginRequest;
import com.diagnostiqai.dto.LoginResponse;
import com.diagnostiqai.repository.AuthTokenRepository;
import com.diagnostiqai.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import java.util.Arrays;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final AuthTokenRepository tokenRepository;
    private final boolean secureCookie;
    public AuthController(AuthService authService, AuthTokenRepository tokenRepository,
                          @Value("${app.jwt.cookie-secure:false}") boolean secureCookie) {
        this.authService=authService; this.tokenRepository=tokenRepository; this.secureCookie=secureCookie;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthService.LoginResult result = authService.login(request);
            ResponseCookie cookie = ResponseCookie.from("authToken", result.token()).httpOnly(true).secure(secureCookie)
                    .sameSite("Lax").path("/").maxAge(Duration.ofMillis(result.maxAgeMs())).build();
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(new LoginResponse(result.username(), result.role()));
        } catch (AuthService.InvalidCredentialsException ex) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid username or password"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            Arrays.stream(cookies).filter(cookie -> "authToken".equals(cookie.getName()))
                    .map(Cookie::getValue).filter(value -> value != null && !value.isBlank())
                    .forEach(tokenRepository::deleteByToken);
        }
        ResponseCookie clearedCookie = ResponseCookie.from("authToken", "").httpOnly(true).secure(secureCookie)
                .sameSite("Lax").path("/").maxAge(Duration.ZERO).build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, clearedCookie.toString()).build();
    }
}

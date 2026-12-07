package com.diagnostiqai.service;

import com.diagnostiqai.dto.LoginRequest;
import com.diagnostiqai.entity.AuthToken;
import com.diagnostiqai.entity.User;
import com.diagnostiqai.repository.AuthTokenRepository;
import com.diagnostiqai.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class AuthService {
    private final UserRepository users;
    private final AuthTokenRepository tokens;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    public AuthService(UserRepository users, AuthTokenRepository tokens, JwtService jwtService) { this.users=users; this.tokens=tokens; this.jwtService=jwtService; }
    @Transactional
    public LoginResult login(LoginRequest request) {
        User user = users.findByUsername(request.username().trim()).orElse(null);
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) throw new InvalidCredentialsException();
        Instant now = Instant.now();
        String jwt = jwtService.createToken(user, now);
        tokens.save(new AuthToken(user, jwt, now.plusMillis(jwtService.getExpirationMs())));
        return new LoginResult(user.getUsername(), user.getRole(), jwt, jwtService.getExpirationMs());
    }
    public record LoginResult(String username, com.diagnostiqai.entity.Role role, String token, long maxAgeMs) { }
    public static class InvalidCredentialsException extends RuntimeException { }
}

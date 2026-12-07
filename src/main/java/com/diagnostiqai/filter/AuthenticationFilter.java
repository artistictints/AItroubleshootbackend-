package com.diagnostiqai.filter;

import com.diagnostiqai.entity.AuthToken;
import com.diagnostiqai.entity.Role;
import com.diagnostiqai.entity.User;
import com.diagnostiqai.repository.AuthTokenRepository;
import com.diagnostiqai.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.Map;

@Component
public class AuthenticationFilter extends OncePerRequestFilter {
    public static final String CURRENT_USER_ATTRIBUTE = "authenticatedUser";
    private final JwtService jwtService;
    private final AuthTokenRepository tokenRepository;

    public AuthenticationFilter(JwtService jwtService, AuthTokenRepository tokenRepository) {
        this.jwtService = jwtService;
        this.tokenRepository = tokenRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "OPTIONS".equalsIgnoreCase(request.getMethod())
                || (("POST".equalsIgnoreCase(request.getMethod()))
                && ("/api/users/register".equals(path) || "/api/auth/login".equals(path)));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        addCorsHeaders(request, response);
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }
        String token = request.getCookies() == null ? null : Arrays.stream(request.getCookies())
                .filter(cookie -> "authToken".equals(cookie.getName())).map(Cookie::getValue).findFirst().orElse(null);
        if (token == null || token.isBlank()) {
            writeJsonError(response, 401, "Authentication required.");
            return;
        }

        try {
            Claims claims = jwtService.parseToken(token);
            AuthToken stored = tokenRepository.findByTokenAndExpiresAtAfter(token, Instant.now()).orElse(null);
            if (stored == null || !stored.getUser().getUsername().equals(claims.getSubject())) {
                writeJsonError(response, 401, "Invalid or expired token.");
                return;
            }
            User user = stored.getUser();
            if (request.getRequestURI().startsWith("/admin") && user.getRole() != Role.ADMIN) {
                writeJsonError(response, 403, "Admin role required.");
                return;
            }
            request.setAttribute(CURRENT_USER_ATTRIBUTE, user);
            chain.doFilter(request, response);
        } catch (JwtException | IllegalArgumentException ex) {
            writeJsonError(response, 401, "Invalid or expired token.");
        }
    }

    private void addCorsHeaders(HttpServletRequest request, HttpServletResponse response) {
        String origin = request.getHeader("Origin");
        if ("http://localhost:5174".equals(origin)) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Vary", "Origin");
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        }
    }

    private void writeJsonError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}

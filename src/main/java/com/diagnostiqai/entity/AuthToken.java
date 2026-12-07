package com.diagnostiqai.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tokens", indexes = @Index(name = "idx_tokens_user_id", columnList = "user_id"), uniqueConstraints = @UniqueConstraint(name = "uk_tokens_value", columnNames = "token"))
public class AuthToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(nullable = false, length = 512)
    private String token;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    protected AuthToken() { }
    public AuthToken(User user, String token, Instant expiresAt) { this.user = user; this.token = token; this.expiresAt = expiresAt; }
    public User getUser() { return user; }
    public String getToken() { return token; }
    public Instant getExpiresAt() { return expiresAt; }
}

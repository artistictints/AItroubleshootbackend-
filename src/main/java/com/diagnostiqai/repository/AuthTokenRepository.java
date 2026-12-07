package com.diagnostiqai.repository;

import com.diagnostiqai.entity.AuthToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface AuthTokenRepository extends JpaRepository<AuthToken, Long> {
    @Query("select t from AuthToken t join fetch t.user where t.token = :token and t.expiresAt > :now")
    Optional<AuthToken> findByTokenAndExpiresAtAfter(@Param("token") String token, @Param("now") Instant now);
    void deleteByToken(String token);
}

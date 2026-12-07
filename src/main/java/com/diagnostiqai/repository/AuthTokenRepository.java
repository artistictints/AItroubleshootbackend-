package com.diagnostiqai.repository;

import com.diagnostiqai.entity.AuthToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthTokenRepository extends JpaRepository<AuthToken, Long> { }

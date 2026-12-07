package com.diagnostiqai.service;

import com.diagnostiqai.dto.RegisterRequest;
import com.diagnostiqai.entity.Role;
import com.diagnostiqai.entity.User;
import com.diagnostiqai.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) { this.userRepository = userRepository; }

    @Transactional
    public User register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsername(username)) throw new IllegalArgumentException("Username is already in use.");
        if (userRepository.existsByEmail(email)) throw new IllegalArgumentException("Email is already in use.");
        try {
            return userRepository.saveAndFlush(new User(username, email, passwordEncoder.encode(request.password()), Role.EMPLOYEE));
        } catch (DataIntegrityViolationException ex) {
            if (userRepository.existsByUsername(username)) throw new IllegalArgumentException("Username is already in use.");
            if (userRepository.existsByEmail(email)) throw new IllegalArgumentException("Email is already in use.");
            throw ex;
        }
    }
}

package com.diagnostiqai.controller;

import com.diagnostiqai.entity.User;
import com.diagnostiqai.filter.AuthenticationFilter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class CurrentUserController {
    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> currentUser(jakarta.servlet.http.HttpServletRequest request) {
        User user = (User) request.getAttribute(AuthenticationFilter.CURRENT_USER_ATTRIBUTE);
        return ResponseEntity.ok(Map.of("username", user.getUsername(), "role", user.getRole().name()));
    }
}

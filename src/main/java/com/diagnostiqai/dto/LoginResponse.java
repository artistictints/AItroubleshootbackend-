package com.diagnostiqai.dto;

import com.diagnostiqai.entity.Role;

public record LoginResponse(String username, Role role) { }

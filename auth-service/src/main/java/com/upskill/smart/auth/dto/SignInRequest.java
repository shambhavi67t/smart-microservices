package com.upskill.smart.auth.dto;

import com.upskill.smart.auth.Role;

public record SignInRequest(String username, String password, Role role) {
}

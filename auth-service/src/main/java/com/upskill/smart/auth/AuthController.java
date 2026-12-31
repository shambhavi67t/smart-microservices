package com.upskill.smart.auth;

import com.upskill.smart.auth.dto.LoginRequest;
import com.upskill.smart.auth.dto.LoginResponse;
import com.upskill.smart.auth.dto.SignInRequest;
import com.upskill.smart.auth.dto.SignInResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public SignInResponse register(@RequestBody SignInRequest signInRequest) {
        return authService.registerUser(signInRequest);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest loginRequest) {
        return authService.login(loginRequest);
    }
}
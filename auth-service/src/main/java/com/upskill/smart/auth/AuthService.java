package com.upskill.smart.auth;

import com.upskill.smart.auth.dto.LoginRequest;
import com.upskill.smart.auth.dto.LoginResponse;
import com.upskill.smart.auth.dto.SignInRequest;
import com.upskill.smart.auth.dto.SignInResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;



    public SignInResponse registerUser(SignInRequest signInRequest) {
        UserEntity user = new UserEntity();
        user.setUsername(signInRequest.username());

        repository.findByUsername(user.getUsername()).ifPresent(existingUser -> {
            throw new RuntimeException("User already exists");
        });

        user.setRole(signInRequest.role());
        user.setPassword(passwordEncoder.encode(signInRequest.password()));
        repository.save(user);

        return new SignInResponse("User Created...!");
    }

    public LoginResponse login(LoginRequest loginRequest) {

        UserEntity user = repository.findByUsername(loginRequest.username())
                .orElseThrow(() -> new RuntimeException("User does not exist"));

        boolean isPasswordCorrect = passwordEncoder.matches(loginRequest.password(), user.getPassword());

        if (!isPasswordCorrect) {
            throw new RuntimeException("Password is incorrect");
        }

        return new LoginResponse(jwtService.generateToken(user.getUsername(), user.getRole()));
    }

}

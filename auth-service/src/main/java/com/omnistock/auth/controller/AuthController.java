package com.omnistock.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.omnistock.auth.entity.User;
import com.omnistock.auth.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(
            AuthService authService) {

        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody User user) {

        String token =
                authService.login(
                        user.getUsername(),
                        user.getPassword()
                );

        return ResponseEntity.ok(token);
    }
}
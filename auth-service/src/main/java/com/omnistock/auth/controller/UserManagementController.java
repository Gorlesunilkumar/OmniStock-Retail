package com.omnistock.auth.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.omnistock.auth.dto.UserCreateRequest;
import com.omnistock.auth.dto.UserResponse;
import com.omnistock.auth.service.AuthService;

@RestController
@RequestMapping("/api/users")
public class UserManagementController {

    private final AuthService authService;

    public UserManagementController(
            AuthService authService
    ) {
        this.authService = authService;
    }


    // =========================================================
    // CREATE USER
    // =========================================================

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @RequestBody UserCreateRequest request
    ) {

        UserResponse response =
                authService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // =========================================================
    // GET ALL USERS
    // =========================================================

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(
                authService.getAllUsers()
        );
    }


    // =========================================================
    // DEACTIVATE USER
    // =========================================================

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<UserResponse> deactivateUser(
            @PathVariable Long id
    ) {

        UserResponse response =
                authService.deactivateUser(id);

        return ResponseEntity.ok(response);
    }


    // =========================================================
    // ACTIVATE USER
    // =========================================================

    @PutMapping("/{id}/activate")
    public ResponseEntity<UserResponse> activateUser(
            @PathVariable Long id
    ) {

        UserResponse response =
                authService.activateUser(id);

        return ResponseEntity.ok(response);
    }
}
package com.omnistock.auth.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnistock.auth.dto.UserCreateRequest;
import com.omnistock.auth.dto.UserResponse;
import com.omnistock.auth.entity.User;
import com.omnistock.auth.repository.UserRepository;
import com.omnistock.auth.security.JwtTokenProvider;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    // =========================================================
    // LOGIN
    // =========================================================

    public String login(
            String username,
            String password
    ) {

        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Invalid username or password"
                        )
                );

        // Block inactive accounts
        if (!user.isActive()) {
            throw new RuntimeException(
                    "Account is inactive. Please contact a manager."
            );
        }

        // Validate password
        if (!passwordEncoder.matches(
                password,
                user.getPassword()
        )) {
            throw new RuntimeException(
                    "Invalid username or password"
            );
        }

        // Generate JWT
        return jwtTokenProvider.generateToken(
                user.getUsername(),
                user.getRole()
        );
    }


    // =========================================================
    // CREATE USER
    // =========================================================

    @Transactional
    public UserResponse createUser(
            UserCreateRequest request
    ) {

        if (request == null) {
            throw new RuntimeException(
                    "User request cannot be null."
            );
        }

        String username =
                request.getUsername() == null
                        ? ""
                        : request.getUsername().trim();

        String password =
                request.getPassword() == null
                        ? ""
                        : request.getPassword();

        String role =
                request.getRole() == null
                        ? ""
                        : request.getRole().trim().toUpperCase();

        // Username validation
        if (username.isBlank()) {
            throw new RuntimeException(
                    "Username is required."
            );
        }

        if (username.length() < 3) {
            throw new RuntimeException(
                    "Username must contain at least 3 characters."
            );
        }

        // Password validation
        if (password.isBlank()) {
            throw new RuntimeException(
                    "Password is required."
            );
        }

        if (password.length() < 6) {
            throw new RuntimeException(
                    "Password must contain at least 6 characters."
            );
        }

        // Role validation
        if (!role.equals("USER")
                && !role.equals("MANAGER")) {

            throw new RuntimeException(
                    "Role must be USER or MANAGER."
            );
        }

        // Duplicate username check
        if (userRepository
                .findByUsername(username)
                .isPresent()) {

            throw new RuntimeException(
                    "Username already exists."
            );
        }

        // Create user
        User user = new User();

        user.setUsername(username);

        user.setPassword(
                passwordEncoder.encode(password)
        );

        user.setRole(role);

        // Newly created accounts are active
        user.setActive(true);

        User savedUser =
                userRepository.save(user);

        return toUserResponse(savedUser);
    }


    // =========================================================
    // GET ALL USERS
    // =========================================================

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository
                .findAll()
                .stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
    }


    // =========================================================
    // DEACTIVATE USER
    // =========================================================

    @Transactional
    public UserResponse deactivateUser(
            Long id
    ) {

        User user = userRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + id
                        )
                );

        // Protect the manager account from accidental disabling
        if ("MANAGER".equalsIgnoreCase(
                user.getRole()
        )) {
            throw new RuntimeException(
                    "Manager accounts cannot be deactivated."
            );
        }

        user.setActive(false);

        User savedUser =
                userRepository.save(user);

        return toUserResponse(savedUser);
    }


    // =========================================================
    // ACTIVATE USER
    // =========================================================

    @Transactional
    public UserResponse activateUser(
            Long id
    ) {

        User user = userRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + id
                        )
                );

        user.setActive(true);

        User savedUser =
                userRepository.save(user);

        return toUserResponse(savedUser);
    }


    // =========================================================
    // USER RESPONSE MAPPER
    // =========================================================

    private UserResponse toUserResponse(
            User user
    ) {

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.isActive()
        );
    }
}
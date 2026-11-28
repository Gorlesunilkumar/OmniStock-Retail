
package com.omnistock.auth.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.omnistock.auth.entity.User;
import com.omnistock.auth.repository.UserRepository;
import com.omnistock.auth.security.JwtTokenProvider;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
            "sunil",
            "encodedPassword",
            "USER",
            true
        );
    }

    @Test
    void loginSuccess() {

        when(userRepository.findByUsername("sunil"))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "encodedPassword"))
            .thenReturn(true);

        when(jwtTokenProvider.generateToken("sunil", "USER"))
            .thenReturn("jwt-token");

        String token = authService.login("sunil", "password123");

        assertEquals("jwt-token", token);
    }

    @Test
    void loginWithInvalidUsername() {

        when(userRepository.findByUsername("wrong"))
            .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
            () -> authService.login("wrong", "password123"));
    }

    @Test
    void loginWithWrongPassword() {

        when(userRepository.findByUsername("sunil"))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrongPassword", "encodedPassword"))
            .thenReturn(false);

        assertThrows(RuntimeException.class,
            () -> authService.login("sunil", "wrongPassword"));
    }

    @Test
    void loginWithInactiveAccount() {

        user.setActive(false);

        when(userRepository.findByUsername("sunil"))
            .thenReturn(Optional.of(user));

        assertThrows(RuntimeException.class,
            () -> authService.login("sunil", "password123"));
    }
}

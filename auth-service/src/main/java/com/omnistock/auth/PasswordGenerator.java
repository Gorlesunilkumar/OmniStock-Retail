package com.omnistock.auth;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String password = "manager123";

        // BCrypt hash currently stored in PostgreSQL
        String storedHash =
                "$2a$10$e2.vz2I5XJL3M9qxKJDzKODhpVOzO5b4wMmlZtkG021KGxKTzXvJi";

        boolean matches =
                encoder.matches(password, storedHash);

        System.out.println("Original Password: " + password);
        System.out.println("Stored BCrypt: " + storedHash);
        System.out.println("Password matches: " + matches);
    }
}
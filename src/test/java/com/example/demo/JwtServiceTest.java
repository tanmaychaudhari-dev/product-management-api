package com.example.demo;

import com.example.demo.service.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {

        byte[] key = new byte[32];

        new SecureRandom().nextBytes(key);

        String secret =
                Base64.getEncoder().encodeToString(key);

        jwtService = new JwtService(secret);
    }

    @Test
    void testGenerateToken() {

        String token = jwtService.generateToken("rahul");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testExtractUsername() {

        String token = jwtService.generateToken("rahul");

        assertEquals(
                "rahul",
                jwtService.extractUsername(token)
        );
    }

    @Test
    void testValidToken() {

        String token = jwtService.generateToken("rahul");

        assertTrue(
                jwtService.isTokenValid(token, "rahul")
        );
    }

    @Test
    void testWrongUsername() {

        String token = jwtService.generateToken("rahul");

        assertFalse(
                jwtService.isTokenValid(token, "admin")
        );
    }

    @Test
    void testInvalidToken() {

        assertFalse(
                jwtService.isTokenValid("invalid-token", "rahul")
        );
    }
}
package com.example.demo;

import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.LoginRequest;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AuthService;
import com.example.demo.service.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void testRegisterSuccess() {

        RegisterRequest request = new RegisterRequest();
        request.setUsername("rahul");
        request.setPassword("rahul123");

        when(userRepository.existsByUsername("rahul"))
                .thenReturn(false);

        when(passwordEncoder.encode("rahul123"))
                .thenReturn("hashedPassword");

        String result = authService.register(request);

        assertEquals("User registered successfully", result);

        verify(userRepository).save(argThat(user ->
                user.getUsername().equals("rahul") &&
                        user.getPassword().equals("hashedPassword") &&
                        user.getRole() == Role.USER
        ));
    }

    @Test
    void testDuplicateUsername() {

        RegisterRequest request = new RegisterRequest();
        request.setUsername("rahul");
        request.setPassword("rahul123");

        when(userRepository.existsByUsername("rahul"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request)
        );

        assertEquals(409, exception.getStatusCode().value());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLoginSuccess() {

        LoginRequest request = new LoginRequest();
        request.setUsername("rahul");
        request.setPassword("rahul123");

        Authentication authentication =
                mock(Authentication.class);

        when(authenticationManager.authenticate(any()))
                .thenReturn(authentication);

        when(authentication.getName())
                .thenReturn("rahul");

        when(jwtService.generateToken("rahul"))
                .thenReturn("sample-jwt-token");

        String result = authService.login(request);

        assertEquals("sample-jwt-token", result);

        verify(jwtService).generateToken("rahul");
    }

    @Test
    void testInvalidLogin() {

        LoginRequest request = new LoginRequest();
        request.setUsername("rahul");
        request.setPassword("wrongpassword");

        when(authenticationManager.authenticate(any()))
                .thenThrow(
                        new BadCredentialsException("Invalid credentials")
                );

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        verify(jwtService, never()).generateToken(anyString());
    }
}
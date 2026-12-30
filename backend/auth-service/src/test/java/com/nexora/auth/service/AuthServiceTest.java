package com.nexora.auth.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.nexora.auth.dto.RegisterRequest;
import com.nexora.auth.repository.AuthUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

class AuthServiceTest {
    private AuthUserRepository users;
    private PasswordEncoder passwords;
    private AuthenticationManager authenticationManager;
    private JwtEncoder jwtEncoder;
    private AuthService service;

    @BeforeEach
    void setUp() {
        users = mock(AuthUserRepository.class);
        passwords = mock(PasswordEncoder.class);
        authenticationManager = mock(AuthenticationManager.class);
        jwtEncoder = mock(JwtEncoder.class);
        service = new AuthService(users, passwords, authenticationManager, jwtEncoder, 3600);
    }

    @Test
    void duplicateEmailDoesNotHashOrStorePassword() {
        when(users.existsByEmailIgnoreCase("reader@example.com")).thenReturn(true);
        RegisterRequest request = new RegisterRequest("Reader", "Reader@Example.com", null, "password123");

        assertThrows(DuplicateEmailException.class, () -> service.register(request));

        verify(users).existsByEmailIgnoreCase("reader@example.com");
        verifyNoInteractions(passwords, authenticationManager, jwtEncoder);
    }
}

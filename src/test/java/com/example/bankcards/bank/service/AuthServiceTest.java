package com.example.bankcards.bank.service;

import com.example.bankcards.bank.dto.AuthRequest;
import com.example.bankcards.bank.dto.AuthResponse;
import com.example.bankcards.bank.dto.RegisterRequest;
import com.example.bankcards.bank.entity.Role;
import com.example.bankcards.bank.exception.AppError;
import com.example.bankcards.bank.exception.UserAlreadyExistsException;
import com.example.bankcards.bank.repository.RoleRepository;
import com.example.bankcards.bank.repository.UserRepository;
import com.example.bankcards.bank.security.JwtUtils;
import com.example.bankcards.bank.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtUtils jwtUtils;
    @InjectMocks
    private AuthService authService;
    @Test
    void registerUser_Success() {
        RegisterRequest request = new RegisterRequest("user", "user@test.com", "password");
        when(userRepository.existsByUsername(any())).thenReturn(false);
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(roleRepository.findByName(any())).thenReturn(Optional.of(new Role()));
        when(passwordEncoder.encode(any())).thenReturn("encodedPassword");

        authService.registerUser(request);

        verify(userRepository, times(1)).save(any());
    }
    @Test
    void registerUser_UsernameTaken() {
        RegisterRequest request = new RegisterRequest("user", "user@test.com", "password");
        when(userRepository.existsByUsername(any())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authService.registerUser(request));
    }
    @Test
    void registerUser_EmailTaken() {
        RegisterRequest request = new RegisterRequest("user", "user@test.com", "password");
        when(userRepository.existsByEmail(any())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authService.registerUser(request));
    }
    @Test
    void authenticateUser_Success() {
        AuthRequest request = new AuthRequest("user", "password");
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(new UserDetailsImpl(1L, "user", "email",
                "password", new HashSet<>()));
        when(jwtUtils.generateJwtToken(any())).thenReturn("jwt-token");

        ResponseEntity<?> response = authService.authenticateUser(request);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(((AuthResponse) response.getBody()).getToken());
    }
    @Test
    void authenticateUser_BadCredentials() {
        AuthRequest request = new AuthRequest("user", "wrong-password");
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        ResponseEntity<?> response = authService.authenticateUser(request);

        assertEquals(401, response.getStatusCodeValue());
        assertEquals("Неправильный логин или пароль", ((AppError) response.getBody()).getMessage());
    }
}

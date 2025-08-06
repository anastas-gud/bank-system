package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.config.SecurityConfig;
import com.example.bankcards.bank.dto.TransactionDTO;
import com.example.bankcards.bank.security.AuthEntryPointJwt;
import com.example.bankcards.bank.security.JwtUtils;
import com.example.bankcards.bank.security.UserDetailsImpl;
import com.example.bankcards.bank.security.UserDetailsServiceImpl;
import com.example.bankcards.bank.service.AuthService;
import com.example.bankcards.bank.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc
public class TransactionControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private TransactionService transactionService;
    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private JwtUtils jwtUtils;
    @MockitoBean
    private UserDetailsServiceImpl userDetailsServiceImpl;
    @MockitoBean
    private AuthEntryPointJwt authEntryPointJwt;
    @Test
    @WithMockUser(roles = "USER")
    void transferBetweenCards_Success() throws Exception {
        UserDetailsImpl userDetails = new UserDetailsImpl(123L, "user", "user@example.com",
                "password", List.of(new SimpleGrantedAuthority("ROLE_USER")));

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());

        SecurityContextHolder.getContext().setAuthentication(authentication);
        TransactionDTO request = new TransactionDTO(1L, 2L, BigDecimal.valueOf(500));
        TransactionDTO response = new TransactionDTO(1L, 2L, BigDecimal.valueOf(500));

        when(transactionService.transferBetweenCards(any(), anyLong())).thenReturn(response);

        mockMvc.perform(post("/transactions/transfer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(500));
        SecurityContextHolder.clearContext();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void transferBetweenCards_ForbiddenForAdmin() throws Exception {
        TransactionDTO request = new TransactionDTO(1L, 2L, BigDecimal.valueOf(500));

        mockMvc.perform(post("/transactions/transfer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}

package com.example.bankcards.bank.controller;
import com.example.bankcards.bank.config.SecurityConfig;
import com.example.bankcards.bank.dto.CardDTO;
import com.example.bankcards.bank.security.AuthEntryPointJwt;
import com.example.bankcards.bank.security.JwtUtils;
import com.example.bankcards.bank.security.UserDetailsImpl;
import com.example.bankcards.bank.security.UserDetailsServiceImpl;
import com.example.bankcards.bank.service.AuthService;
import com.example.bankcards.bank.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(UserCardController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc
public class UserCardControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private CardService cardService;
    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private JwtUtils jwtUtils;
    @MockitoBean
    private UserDetailsServiceImpl userDetailsServiceImpl;
    @MockitoBean
    private AuthEntryPointJwt authEntryPointJwt;
    private UserDetailsImpl testUser;
    @BeforeEach
    void setContext() {
        testUser = new UserDetailsImpl(
                1L,
                "user",
                "user@example.com",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                testUser,
                null,
                testUser.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }
    @Test
    @WithMockUser(roles = "USER")
    void getUserCards_Success() throws Exception {
        CardDTO card = new CardDTO(1L, "**** **** **** 1234",
                1L, LocalDate.now(), "ACTIVE", BigDecimal.valueOf(1000));
        List<CardDTO> content = Collections.singletonList(card);
        Page<CardDTO> page = new PageImpl<>(content, PageRequest.of(0, 10), 1);

        when(cardService.getUserCards(eq(1L), any(), eq(0), eq(10))).thenReturn(page);

        mockMvc.perform(get("/user/cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].balance").value(1000));
    }

    @Test
    @WithMockUser(roles = "USER")
    void requestBlockCard_Success() throws Exception {
        CardDTO response = new CardDTO(1L, "**** **** **** 1234", 1L, LocalDate.now(), "BLOCKED", BigDecimal.ZERO);

        when(cardService.requestBlockCard(eq(1L), eq(1L))).thenReturn(response);

        mockMvc.perform(post("/user/cards/1/request-block")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void requestBlockCard_AccessDenied_Fail() throws Exception {
        when(cardService.requestBlockCard(eq(1L), eq(1L)))
                .thenThrow(new AccessDeniedException("Access denied"));

        mockMvc.perform(post("/user/cards/1/request-block")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getCardBalance_Success() throws Exception {
        when(cardService.getCardBalance(eq(1L), eq(1L))).thenReturn(BigDecimal.valueOf(1500));

        mockMvc.perform(get("/user/cards/1/balance"))
                .andExpect(status().isOk())
                .andExpect(content().string("1500"));
    }
}

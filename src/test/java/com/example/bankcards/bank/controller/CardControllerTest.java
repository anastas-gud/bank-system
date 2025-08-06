package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.config.SecurityConfig;
import com.example.bankcards.bank.dto.CardCreateDTO;
import com.example.bankcards.bank.dto.CardDTO;
import com.example.bankcards.bank.entity.Card;
import com.example.bankcards.bank.security.AuthEntryPointJwt;
import com.example.bankcards.bank.security.JwtUtils;
import com.example.bankcards.bank.security.UserDetailsServiceImpl;
import com.example.bankcards.bank.service.AuthService;
import com.example.bankcards.bank.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CardController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc
public class CardControllerTest {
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
    @Test
    @WithMockUser(roles = "ADMIN")
    void createCard_Success() throws Exception {
        CardCreateDTO request = new CardCreateDTO(1L,
                LocalDate.now().plusYears(3),
                BigDecimal.valueOf(1000));
        CardDTO response = new CardDTO(1L, "**** **** **** 1234",
                1L, request.getExpirationDate(), "ACTIVE", request.getInitialBalance());

        when(cardService.createCard(any())).thenReturn(response);

        mockMvc.perform(post("/cards")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.maskedCardNumber").value("**** **** **** 1234"));
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    void blockCard_Success() throws Exception {
        CardDTO response = new CardDTO(1L, "**** **** **** 1234",
                1L, LocalDate.now(), "BLOCKED", BigDecimal.ZERO);

        when(cardService.updateCardStatus(anyLong(),
                eq(Card.CardStatus.BLOCKED))).thenReturn(response);

        mockMvc.perform(put("/cards/1/block")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    void activeCard_Success() throws Exception {
        CardDTO response = new CardDTO(1L, "**** **** **** 1234",
                1L, LocalDate.now(), "ACTIVE", BigDecimal.ZERO);

        when(cardService.updateCardStatus(anyLong(),
                eq(Card.CardStatus.ACTIVE))).thenReturn(response);

        mockMvc.perform(put("/cards/1/active")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCard_Success() throws Exception {
        mockMvc.perform(delete("/cards/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(cardService, times(1)).deleteCard(1L);
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllCards_Success() throws Exception {
        List<CardDTO> cardList = List.of(
                new CardDTO(1L, "**** **** **** 1234", 1L,
                        LocalDate.now().plusYears(1), "ACTIVE", BigDecimal.valueOf(1000)),
                new CardDTO(2L, "**** **** **** 5678", 1L,
                        LocalDate.now().plusYears(2), "ACTIVE", BigDecimal.valueOf(2000))
        );

        Page<CardDTO> page = new PageImpl<>(cardList, PageRequest.of(0, 10), 2);

        when(cardService.getAllCards(0, 10)).thenReturn(page);

        mockMvc.perform(get("/cards")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].maskedCardNumber").value("**** **** **** 1234"))
                .andExpect(jsonPath("$.content[1].id").value(2L))
                .andExpect(jsonPath("$.totalElements").value(2));
    }
    @Test
    @WithMockUser(roles = "USER")
    void getAllCards_ForbiddenForUser_Fail() throws Exception {
        mockMvc.perform(get("/cards"))
                .andExpect(status().isForbidden());
    }
}

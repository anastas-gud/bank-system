package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.config.SecurityConfig;
import com.example.bankcards.bank.dto.UserDTO;
import com.example.bankcards.bank.security.AuthEntryPointJwt;
import com.example.bankcards.bank.security.JwtUtils;
import com.example.bankcards.bank.security.UserDetailsServiceImpl;
import com.example.bankcards.bank.service.AuthService;
import com.example.bankcards.bank.service.CardService;
import com.example.bankcards.bank.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc
public class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private UserService userService;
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
    void getAllUsers_Success() throws Exception {
        UserDTO user = new UserDTO(1L, "admin", "admin@bank.com", Set.of("ROLE_ADMIN"));
        Page<UserDTO> page = new PageImpl<>(Collections.singletonList(user));

        when(userService.getAllUsers(anyInt(), anyInt())).thenReturn(page);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].username").value("admin"))
                .andExpect(jsonPath("$.content[0].roles[0]").value("ROLE_ADMIN"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllUsers_ForbiddenForUser() throws Exception {
        mockMvc.perform(get("/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUserRoles_Success() throws Exception {
        UserDTO response = new UserDTO(1L, "user", "user@bank.com", Set.of("ROLE_ADMIN"));

        when(userService.updateUserRoles(anyLong(), anySet())).thenReturn(response);

        mockMvc.perform(put("/users/1/roles")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Set.of("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]").value("ROLE_ADMIN"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUser_Success() throws Exception {
        doNothing().when(userService).deleteUser(anyLong());

        mockMvc.perform(delete("/users/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}

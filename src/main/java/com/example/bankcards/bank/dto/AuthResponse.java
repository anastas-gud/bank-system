package com.example.bankcards.bank.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ с данными аутентификации")
public class AuthResponse {
    @Schema(description = "JWT токен доступа",
            example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;

    @Schema(description = "Логин аутентифицированного пользователя",
            example = "user123")
    private String username;

    @Schema(description = "Роли пользователя",
            example = "[\"ROLE_USER\"]",
            type = "array")
    private Set<String> roles;
}
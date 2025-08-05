package com.example.bankcards.bank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на аутентификацию")
public class AuthRequest {
    @Schema(description = "Логин пользователя",
            example = "user123",
            required = true,
            minLength = 3,
            maxLength = 20)
    private String username;

    @Schema(description = "Пароль пользователя",
            example = "securePassword123",
            required = true,
            minLength = 6,
            maxLength = 40)
    private String password;
}
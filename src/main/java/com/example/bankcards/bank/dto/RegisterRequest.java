package com.example.bankcards.bank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на регистрацию нового пользователя")
public class RegisterRequest {
    @NotBlank
    @Size(min = 3, max = 20)
    @Schema(description = "Логин пользователя (3-20 символов)",
            example = "new_user",
            required = true,
            minLength = 3,
            maxLength = 20)
    private String username;

    @NotBlank
    @Size(min = 6, max = 40)
    @Schema(description = "Пароль пользователя (6-40 символов)",
            example = "SecurePass123!",
            required = true,
            minLength = 6,
            maxLength = 40)
    private String password;

    @NotBlank
    @Size(max = 50)
    @Email
    @Schema(description = "Электронная почта пользователя",
            example = "user@example.com",
            required = true,
            format = "email",
            maxLength = 50)
    private String email;
}
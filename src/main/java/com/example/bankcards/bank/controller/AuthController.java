package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.dto.AuthRequest;
import com.example.bankcards.bank.dto.AuthResponse;
import com.example.bankcards.bank.dto.RegisterRequest;
import com.example.bankcards.bank.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
@Tag(name = "Аутентификация", description = "API для регистрации и входа в систему")
public class AuthController {
    @Autowired
    private final AuthService authService;

    @Operation(summary = "Аутентификация пользователя",
            description = "Выполняет вход пользователя и возвращает JWT токен")
    @ApiResponse(responseCode = "200", description = "Успешная аутентификация",
            content = @Content(schema = @Schema(implementation = AuthResponse.class)))
    @ApiResponse(responseCode = "401", description = "Неверные учетные данные",
            content = @Content(schema = @Schema(hidden = true)))
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные для входа в систему",
                    required = true,
                    content = @Content(
                            examples = {
                                    @ExampleObject(
                                            name = "Аутентификация обычного пользователя",
                                            summary = "Стандартный вход",
                                            value = """
                                                        {
                                                          "username": "user123",
                                                          "password": "password123"
                                                        }
                                                    """
                                    )
                            },
                            schema = @Schema(implementation = AuthRequest.class)
                    )
            )
            @Valid @RequestBody AuthRequest authRequest) {

        return authService.authenticateUser(authRequest);
    }

    @Operation(summary = "Регистрация пользователя",
            description = "Создает нового пользователя в системе")
    @ApiResponse(responseCode = "200", description = "Пользователь успешно зарегистрирован")
    @ApiResponse(responseCode = "400", description = "Неверные данные для регистрации",
            content = @Content(schema = @Schema(hidden = true)))
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные для регистрации нового пользователя",
                    required = true,
                    content = @Content(
                            examples = {
                                    @ExampleObject(
                                            name = "Регистрация обычного пользователя",
                                            summary = "Стандартная регистрация",
                                            value = """
                                                        {
                                                          "username": "new_user",
                                                          "password": "SecurePass123!",
                                                          "email": "new.user@example.com"
                                                        }
                                                    """
                                    )
                            },
                            schema = @Schema(implementation = RegisterRequest.class)
                    )
            )
            @Valid @RequestBody RegisterRequest registerRequest) {

        authService.registerUser(registerRequest);
        return ResponseEntity.ok().build();
    }
}
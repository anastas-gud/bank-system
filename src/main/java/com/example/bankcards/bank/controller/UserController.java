package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.dto.UserDTO;
import com.example.bankcards.bank.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "JWT")
@ApiResponse(
        responseCode = "401",
        description = "Требуется аутентификация",
        content = @Content(schema = @Schema(hidden = true)))
@Tag(name = "Управление пользователями", description = "API для администратора по управлению пользователями")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Получить всех пользователей",
            description = "Возвращает страницу с пользователями с пагинацией")
    @ApiResponse(responseCode = "200", description = "Список пользователей успешно получен")
    @GetMapping
    public ResponseEntity<Page<UserDTO>> getAllUsers(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") @Min(0) int page,

            @Parameter(description = "Количество элементов на странице (1-100)", example = "10")
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        Page<UserDTO> users = userService.getAllUsers(page, size);
        return ResponseEntity.ok(users);
    }

    @Operation(summary = "Обновить роли пользователя",
            description = "Обновляет набор ролей для указанного пользователя")
    @ApiResponse(responseCode = "200", description = "Роли пользователя успешно обновлены",
            content = @Content(schema = @Schema(implementation = UserDTO.class)))
    @PutMapping("/{userId}/roles")
    public ResponseEntity<UserDTO> updateUserRoles(
            @Parameter(description = "ID пользователя", example = "1")
            @PathVariable Long userId,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Набор новых ролей пользователя",
                    required = true,
                    content = @Content(
                            examples = {
                                    @ExampleObject(
                                            name = "Назначение роли USER",
                                            value = """
                                                        ["ROLE_USER"]
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "Назначение ролей USER и ADMIN",
                                            value = """
                                                        ["ROLE_USER", "ROLE_ADMIN"]
                                                    """
                                    )
                            },
                            schema = @Schema(
                                    type = "array",
                                    example = "[\"ROLE_USER\", \"ROLE_ADMIN\"]",
                                    description = "Массив строк с названиями ролей"
                            )
                    )
            )
            @RequestBody Set<String> roles) {

        UserDTO userDTO = userService.updateUserRoles(userId, roles);
        return ResponseEntity.ok(userDTO);
    }

    @Operation(summary = "Удалить пользователя",
            description = "Удаляет пользователя по указанному ID")
    @ApiResponse(responseCode = "204", description = "Пользователь успешно удален")
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID пользователя", example = "1")
            @PathVariable Long userId) {

        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}

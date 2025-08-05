package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.dto.CardDTO;
import com.example.bankcards.bank.security.UserDetailsImpl;
import com.example.bankcards.bank.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/user/cards")
@PreAuthorize("hasRole('USER')")
@SecurityRequirement(name = "JWT")
@ApiResponse(
        responseCode = "401",
        description = "Требуется аутентификация",
        content = @Content(schema = @Schema(hidden = true)))
@Tag(name = "Управление картами пользователя", description = "API для работы с картами текущего пользователя")
public class UserCardController {
    private final CardService cardService;

    @Autowired
    public UserCardController(CardService cardService){
        this.cardService = cardService;
    }

    @Operation(summary = "Получить карты пользователя",
            description = "Возвращает страницу с картами текущего пользователя")
    @ApiResponse(responseCode = "200", description = "Список карт успешно получен")
    @GetMapping
    public ResponseEntity<Page<CardDTO>> getUserCards(
            @Parameter(description = "Статус карты для фильтрации", example = "ACTIVE")
            @RequestParam(required = false) String status,

            @Parameter(description = "Номер страницы", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Количество элементов на странице", example = "10")
            @RequestParam(defaultValue = "10") int size) {

        UserDetailsImpl userDetails = getCurrentUser();
        Page<CardDTO> cards = cardService.getUserCards(userDetails.getId(), status, page, size);
        return ResponseEntity.ok(cards);
    }

    @Operation(summary = "Запрос на блокировку карты",
            description = "Отправляет запрос на блокировку указанной карты")
    @ApiResponse(responseCode = "200", description = "Запрос на блокировку успешно отправлен")
    @PostMapping("/{cardId}/request-block")
    public ResponseEntity<CardDTO> requestBlockCard(
            @Parameter(description = "ID карты", example = "2")
            @PathVariable Long cardId) {

        UserDetailsImpl userDetails = getCurrentUser();
        CardDTO cardDTO = cardService.requestBlockCard(cardId, userDetails.getId());
        return ResponseEntity.ok(cardDTO);
    }

    @Operation(summary = "Получить баланс карты",
            description = "Возвращает текущий баланс указанной карты")
    @ApiResponse(responseCode = "200", description = "Баланс карты успешно получен")
    @GetMapping("/{cardId}/balance")
    public ResponseEntity<BigDecimal> getCardBalance(
            @Parameter(description = "ID карты", example = "2")
            @PathVariable Long cardId) {

        UserDetailsImpl userDetails = getCurrentUser();
        BigDecimal balance = cardService.getCardBalance(cardId, userDetails.getId());
        return ResponseEntity.ok(balance);
    }

    private UserDetailsImpl getCurrentUser() {
        return (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}

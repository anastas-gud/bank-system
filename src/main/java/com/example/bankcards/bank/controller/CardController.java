package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.dto.CardCreateDTO;
import com.example.bankcards.bank.dto.CardDTO;
import com.example.bankcards.bank.entity.Card;
import com.example.bankcards.bank.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cards")
@PreAuthorize("hasRole('ADMIN')")
@Validated
@SecurityRequirement(name = "JWT")
@ApiResponse(
        responseCode = "401",
        description = "Требуется аутентификация",
        content = @Content(schema = @Schema(hidden = true)))
@Tag(name = "Управление картами", description = "API для администратора по управлению картами")
public class CardController {
    private final CardService cardService;

    @Autowired
    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @Operation(summary = "Создать новую карту",
            description = "Создает новую карту с указанными параметрами")
    @ApiResponse(responseCode = "201", description = "Карта успешно создана",
            content = @Content(schema = @Schema(implementation = CardDTO.class)))
    @ApiResponse(responseCode = "400", description = "Неверные параметры карты",
            content = @Content(schema = @Schema(hidden = true)))
    @PostMapping
    public ResponseEntity<CardDTO> createCard(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные для создания новой карты",
                    required = true,
                    content = @Content(
                            examples = {
                                    @ExampleObject(
                                            name = "Стандартная карта",
                                            summary = "Пример создания карты с начальным балансом",
                                            value = """
                                                        {
                                                          "ownerId": 1,
                                                          "expirationDate": "2027-12-31",
                                                          "initialBalance": 1000.00
                                                        }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "Карта с нулевым балансом",
                                            summary = "Пример создания карты без начального баланса",
                                            value = """
                                                        {
                                                          "ownerId": 2,
                                                          "expirationDate": "2029-06-30",
                                                          "initialBalance": 0.00
                                                        }
                                                    """
                                    )
                            },
                            schema = @Schema(implementation = CardCreateDTO.class)
                    )
            )
            @Valid @RequestBody CardCreateDTO cardCreateDTO) {

        CardDTO cardDTO = cardService.createCard(cardCreateDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(cardDTO);
    }

    @Operation(summary = "Получить все карты",
            description = "Возвращает страницу со всеми картами с пагинацией")
    @ApiResponse(responseCode = "200", description = "Список карт успешно получен")
    @GetMapping
    public ResponseEntity<Page<CardDTO>> getAllCards(
            @Parameter(description = "Номер страницы", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Количество элементов на странице", example = "10")
            @RequestParam(defaultValue = "10") int size) {

        Page<CardDTO> cards = cardService.getAllCards(page, size);
        return ResponseEntity.ok(cards);
    }

    @Operation(summary = "Заблокировать карту",
            description = "Блокирует указанную карту")
    @ApiResponse(responseCode = "200", description = "Карта успешно заблокирована")
    @PutMapping("/{cardId}/block")
    public ResponseEntity<CardDTO> blockCard(
            @Parameter(description = "ID карты", example = "123")
            @PathVariable Long cardId) {

        CardDTO cardDTO = cardService.updateCardStatus(cardId, Card.CardStatus.BLOCKED);
        return ResponseEntity.ok(cardDTO);
    }

    @Operation(summary = "Активировать карту",
            description = "Активирует указанную карту")
    @ApiResponse(responseCode = "200", description = "Карта успешно активирована")
    @PutMapping("/{cardId}/active")
    public ResponseEntity<CardDTO> activeCard(
            @Parameter(description = "ID карты", example = "123")
            @PathVariable Long cardId) {

        CardDTO cardDTO = cardService.updateCardStatus(cardId, Card.CardStatus.ACTIVE);
        return ResponseEntity.ok(cardDTO);
    }

    @Operation(summary = "Удалить карту",
            description = "Удаляет указанную карту")
    @ApiResponse(responseCode = "204", description = "Карта успешно удалена")
    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> deleteCard(
            @Parameter(description = "ID карты", example = "123")
            @PathVariable Long cardId) {

        cardService.deleteCard(cardId);
        return ResponseEntity.noContent().build();
    }
}

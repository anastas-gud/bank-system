package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.dto.TransactionDTO;
import com.example.bankcards.bank.security.UserDetailsImpl;
import com.example.bankcards.bank.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
@PreAuthorize("hasRole('USER')")
@Validated
@SecurityRequirement(name = "JWT")
@ApiResponse(
        responseCode = "401",
        description = "Требуется аутентификация",
        content = @Content(schema = @Schema(hidden = true)))
@Tag(name = "Управление транзакциями", description = "API для работы с транзакциями между картами")
public class TransactionController {
    private final TransactionService transactionService;

    @Autowired
    public TransactionController(TransactionService transactionService){
        this.transactionService = transactionService;
    }

    @Operation(summary = "Перевод между картами",
            description = "Выполняет перевод средств между картами текущего пользователя")
    @ApiResponse(responseCode = "200", description = "Транзакция успешно выполнена",
            content = @Content(schema = @Schema(implementation = TransactionDTO.class)))
    @ApiResponse(responseCode = "400", description = "Неверные параметры транзакции",
            content = @Content(schema = @Schema(hidden = true)))
    @PostMapping("/transfer")
    public ResponseEntity<TransactionDTO> transferBetweenCards(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные для перевода между картами",
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Пример перевода",
                                    summary = "Стандартный перевод",
                                    value = """
                                                {
                                                  "sourceCardId": 1,
                                                  "targetCardId": 3,
                                                  "amount": 50.00
                                                }
                                            """
                            )
                    )

            )
            @Valid @RequestBody TransactionDTO request) {

        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        TransactionDTO transactionDTO = transactionService.transferBetweenCards(request, userDetails.getId());
        return ResponseEntity.ok(transactionDTO);
    }
}
package com.example.bankcards.bank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO для проведения транзакции")
public class TransactionDTO {
    @NotNull
    @Schema(description = "ID карты отправителя", example = "1", required = true)
    private Long sourceCardId;

    @NotNull
    @Schema(description = "ID карты получателя", example = "2", required = true)
    private Long targetCardId;

    @NotNull
    @DecimalMin(value = "0.01", message = "Сумма должна быть не менее 0.01")
    @Schema(description = "Сумма перевода", example = "100.00", required = true)
    private BigDecimal amount;
}
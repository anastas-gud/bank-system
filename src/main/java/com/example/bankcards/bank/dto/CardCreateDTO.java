package com.example.bankcards.bank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO для создания новой карты")
public class CardCreateDTO {
    @NotNull
    @Schema(description = "ID владельца карты", example = "1", required = true)
    private Long ownerId;

    @NotNull
    @Future(message = "Дата окончания должна быть в будущем")
    @Schema(description = "Дата окончания действия карты (YYYY-MM-DD)", example = "2028-12-31", required = true)
    private LocalDate expirationDate;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Schema(description = "Начальный баланс карты", example = "100.00", required = true)
    private BigDecimal initialBalance;
}
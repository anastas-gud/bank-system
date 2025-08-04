package com.example.bankcards.bank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardDTO {
    private Long id;
    private String maskedCardNumber;
    private Long ownerId;
    private LocalDate expirationDate;
    private String status;
    private BigDecimal balance;
}
package com.example.bankcards.bank.service;

import com.example.bankcards.bank.dto.TransactionDTO;
import com.example.bankcards.bank.entity.Card;
import com.example.bankcards.bank.entity.Transaction;
import com.example.bankcards.bank.exception.BusinessException;
import com.example.bankcards.bank.exception.ResourceNotFoundException;
import com.example.bankcards.bank.repository.CardRepository;
import com.example.bankcards.bank.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Transactional
public class TransactionService {
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final CardService cardService;
    @Autowired
    public TransactionService(CardRepository cardRepository,
                              TransactionRepository transactionRepository,
                              CardService cardService){
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
        this.cardService = cardService;
    }

    public TransactionDTO transferBetweenCards(TransactionDTO request, Long userId) {
        cardService.checkAndUpdateExpiredStatus();
        Card sourceCard = cardRepository.findById(request.getSourceCardId())
                .orElseThrow(() -> new ResourceNotFoundException("Source card not found"));

        Card targetCard = cardRepository.findById(request.getTargetCardId())
                .orElseThrow(() -> new ResourceNotFoundException("Target card not found"));


        if (!sourceCard.getOwner().getId().equals(userId) ||
                !targetCard.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("Both cards must belong to you");
        }

        validateCardStatus(sourceCard);
        validateCardStatus(targetCard);

        if (sourceCard.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException("Insufficient funds");
        }

        sourceCard.setBalance(sourceCard.getBalance().subtract(request.getAmount()));
        targetCard.setBalance(targetCard.getBalance().add(request.getAmount()));

        cardRepository.save(sourceCard);
        cardRepository.save(targetCard);

        Transaction transaction = saveTransaction(sourceCard, targetCard,
                request.getAmount(), "SUCCESS");

        return convertToDTO(transaction);
    }

    private void validateCardStatus(Card card) {
        if (card.getStatus() != Card.CardStatus.ACTIVE) {
            throw new BusinessException("Card must be active: " + card.getId());
        }
    }

    private Transaction saveTransaction(Card sourceCard, Card targetCard, BigDecimal amount, String status){
        Transaction transaction = Transaction.builder()
                .sourceCard(sourceCard)
                .targetCard(targetCard)
                .amount(amount)
                .timestamp(LocalDateTime.now())
                .status(status)
                .build();
        return transactionRepository.save(transaction);
    }

    private TransactionDTO convertToDTO(Transaction transaction) {
        return TransactionDTO.builder()
                .sourceCardId(transaction.getSourceCard().getId())
                .targetCardId(transaction.getTargetCard().getId())
                .amount(transaction.getAmount())
                .build();
    }
}

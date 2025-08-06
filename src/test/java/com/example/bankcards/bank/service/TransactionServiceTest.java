package com.example.bankcards.bank.service;

import com.example.bankcards.bank.dto.TransactionDTO;
import com.example.bankcards.bank.entity.Card;
import com.example.bankcards.bank.entity.User;
import com.example.bankcards.bank.exception.BusinessException;
import com.example.bankcards.bank.repository.CardRepository;
import com.example.bankcards.bank.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {
    @Mock
    private CardRepository cardRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private CardService cardService;
    @InjectMocks
    private TransactionService transactionService;
    @Test
    void transferBetweenCards_Success() {
        User owner = new User();
        owner.setId(1L);

        Card source = new Card();
        source.setId(1L);
        source.setOwner(owner);
        source.setBalance(BigDecimal.valueOf(1000));
        source.setStatus(Card.CardStatus.ACTIVE);

        Card target = new Card();
        target.setId(2L);
        target.setOwner(owner);
        target.setBalance(BigDecimal.ZERO);
        target.setStatus(Card.CardStatus.ACTIVE);

        TransactionDTO request = new TransactionDTO(1L, 2L, BigDecimal.valueOf(500));

        when(cardRepository.findById(1L)).thenReturn(Optional.of(source));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(target));
        when(cardRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TransactionDTO result = transactionService.transferBetweenCards(request, 1L);

        assertEquals(BigDecimal.valueOf(500), source.getBalance());
        assertEquals(BigDecimal.valueOf(500), target.getBalance());
        assertEquals(500, result.getAmount().intValue());
        verify(cardRepository, times(2)).save(any());
        verify(transactionRepository).save(any());
    }

    @Test
    void transferBetweenCards_InsufficientFunds_Fail() {
        Long userId = 1L;
        User owner = new User();
        owner.setId(userId);

        Card sourceCard = new Card();
        sourceCard.setId(1L);
        sourceCard.setOwner(owner);
        sourceCard.setStatus(Card.CardStatus.ACTIVE);
        sourceCard.setBalance(new BigDecimal("50.00"));

        Card targetCard = new Card();
        targetCard.setId(2L);
        targetCard.setOwner(owner);
        targetCard.setStatus(Card.CardStatus.ACTIVE);

        TransactionDTO request = new TransactionDTO(1L, 2L, new BigDecimal("100.00"));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(sourceCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(targetCard));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                transactionService.transferBetweenCards(request, userId));
        assertEquals("Insufficient funds", exception.getMessage());
    }

    @Test
    void transferBetweenCards_NotSameOwner_Fail() {
        User owner = new User();
        owner.setId(1L);

        User owner2 = new User();
        owner.setId(2L);

        Card source = new Card();
        source.setId(1L);
        source.setOwner(owner);

        Card target = new Card();
        target.setId(2L);
        target.setOwner(owner2);

        TransactionDTO request = new TransactionDTO(1L, 2L, BigDecimal.valueOf(500));

        when(cardRepository.findById(1L)).thenReturn(Optional.of(source));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(target));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () ->
                transactionService.transferBetweenCards(request, 1L));
        assertEquals("Both cards must belong to you", exception.getMessage());
    }

    @Test
    void transferBetweenCards_InactiveCard_Fail() {
        User owner = new User();
        owner.setId(1L);

        Card source = new Card();
        source.setOwner(owner);
        source.setStatus(Card.CardStatus.BLOCKED);

        Card target = new Card();
        target.setOwner(owner);
        target.setStatus(Card.CardStatus.ACTIVE);

        TransactionDTO request = new TransactionDTO(1L, 2L, BigDecimal.valueOf(500));

        when(cardRepository.findById(1L)).thenReturn(Optional.of(source));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(target));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                transactionService.transferBetweenCards(request, 1L));
        assertTrue(exception.getMessage().contains("Card must be active"));
    }
}

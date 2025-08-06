package com.example.bankcards.bank.service;

import com.example.bankcards.bank.dto.CardCreateDTO;
import com.example.bankcards.bank.dto.CardDTO;
import com.example.bankcards.bank.entity.Card;
import com.example.bankcards.bank.entity.User;
import com.example.bankcards.bank.exception.BusinessException;
import com.example.bankcards.bank.exception.ResourceNotFoundException;
import com.example.bankcards.bank.repository.CardRepository;
import com.example.bankcards.bank.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CardServiceTest {
    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private CardService cardService;
    @Test
    void createCard_Success() {
        CardCreateDTO dto = new CardCreateDTO(1L, LocalDate.now().plusYears(3), BigDecimal.valueOf(1000));
        User user = new User();
        user.setId(1L);

        when(userRepository.findById(any())).thenReturn(Optional.of(user));
        when(cardRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CardDTO result = cardService.createCard(dto);

        assertNotNull(result);
        assertEquals("ACTIVE", result.getStatus());
        verify(cardRepository, times(1)).save(any());
    }
    @Test
    void updateCardStatus_Success() {
        User user=new User();
        user.setId(2L);
        Card card = new Card();
        card.setStatus(Card.CardStatus.ACTIVE);
        card.setOwner(user);

        when(cardRepository.findById(any())).thenReturn(Optional.of(card));
        when(cardRepository.save(any())).thenReturn(card);

        CardDTO result = cardService.updateCardStatus(1L, Card.CardStatus.BLOCKED);

        assertEquals("BLOCKED", result.getStatus());
    }
    @Test
    void updateCardStatus_ExpiredToActive_Fail() {
        Card card = new Card();
        card.setStatus(Card.CardStatus.EXPIRED);

        when(cardRepository.findById(any())).thenReturn(Optional.of(card));

        assertThrows(BusinessException.class, () ->
                cardService.updateCardStatus(1L, Card.CardStatus.ACTIVE));
    }
    @Test
    void deleteCard_Success() {
        Card card = new Card();
        card.setBalance(BigDecimal.ZERO);

        when(cardRepository.findById(any())).thenReturn(Optional.of(card));

        cardService.deleteCard(1L);

        verify(cardRepository, times(1)).delete(any());
    }
    @Test
    void deleteCard_PositiveBalance_Fail() {
        Card card = new Card();
        card.setBalance(BigDecimal.TEN);

        when(cardRepository.findById(any())).thenReturn(Optional.of(card));

        assertThrows(BusinessException.class, () -> cardService.deleteCard(1L));
    }
    @Test
    void getAllCards_Success() {
        User user = new User();
        user.setId(2L);
        Card card = new Card();
        card.setId(1L);
        card.setOwner(user);
        card.setStatus(Card.CardStatus.ACTIVE);
        Page<Card> page = new PageImpl<>(List.of(card));

        when(cardRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<CardDTO> result = cardService.getAllCards(0, 10);

        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getId());
    }
    @Test
    void getUserCards_Success() {
        User user = new User();
        user.setId(2L);
        Card card = new Card();
        card.setId(1L);
        card.setOwner(user);
        card.setStatus(Card.CardStatus.ACTIVE);
        Page<Card> page = new PageImpl<>(List.of(card));

        when(cardRepository.findByOwnerId(any(), any(Pageable.class))).thenReturn(page);

        Page<CardDTO> result = cardService.getUserCards(1L, null, 0, 10);

        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getId());
    }
    @Test
    void getUserCardsWithStatus_Success() {
        User user = new User();
        user.setId(2L);
        Card card = new Card();
        card.setId(1L);
        card.setOwner(user);
        card.setStatus(Card.CardStatus.ACTIVE);
        Page<Card> page = new PageImpl<>(List.of(card));

        when(cardRepository.findByOwnerIdAndStatus(any(), any(), any(Pageable.class))).thenReturn(page);

        Page<CardDTO> result = cardService.getUserCards(1L, "ACTIVE", 0, 10);

        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getId());
        assertEquals("ACTIVE", result.getContent().get(0).getStatus());
    }
    @Test
    void requestBlockCard_Success() {
        User owner = new User();
        owner.setId(1L);

        Card card = new Card();
        card.setOwner(owner);
        card.setStatus(Card.CardStatus.ACTIVE);

        when(cardRepository.findById(any())).thenReturn(Optional.of(card));
        when(cardRepository.save(any())).thenReturn(card);

        CardDTO result = cardService.requestBlockCard(1L, 1L);

        assertEquals("BLOCKED", result.getStatus());
    }
    @Test
    void requestBlockCard_AccessDenied_Fail() {
        Long cardId = 1L;
        Long ownerId = 1L;
        Long wrongUserId = 999L;

        User owner = new User();
        owner.setId(ownerId);

        Card card = new Card();
        card.setId(cardId);
        card.setOwner(owner);
        card.setStatus(Card.CardStatus.ACTIVE);

        when(cardRepository.findAllByExpirationDateBeforeAndStatusNot(any(), any()))
                .thenReturn(Collections.emptyList());

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            cardService.requestBlockCard(cardId, wrongUserId);
        });

        assertEquals("You don't own this card", exception.getMessage());
    }
    @Test
    void requestBlockCard_BusinessException_Fail() {
        Long cardId = 1L;
        Long ownerId = 1L;

        User owner = new User();
        owner.setId(ownerId);

        Card card = new Card();
        card.setId(cardId);
        card.setOwner(owner);
        card.setStatus(Card.CardStatus.EXPIRED);

        when(cardRepository.findAllByExpirationDateBeforeAndStatusNot(any(), any()))
                .thenReturn(Collections.emptyList());

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            cardService.requestBlockCard(cardId, ownerId);
        });

        assertEquals("Only active cards can be blocked", exception.getMessage());
        assertNotEquals(Card.CardStatus.ACTIVE, card.getStatus());
    }
    @Test
    void getCardBalance_Success(){
        Long cardId = 1L;
        Long userId = 1L;
        BigDecimal expectedBalance = new BigDecimal("1000.00");

        User owner = new User();
        owner.setId(userId);

        Card card = new Card();
        card.setId(cardId);
        card.setOwner(owner);
        card.setBalance(expectedBalance);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        BigDecimal result = cardService.getCardBalance(cardId, userId);

        assertEquals(expectedBalance, result);
        verify(cardRepository).findById(cardId);
    }
    @Test
    void getCardBalance_CardNotFount_Fail(){
        Long cardId = 999L;
        Long userId = 1L;

        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> cardService.getCardBalance(cardId, userId));

        assertEquals("Card not found", exception.getMessage());
        verify(cardRepository).findById(cardId);
    }
    @Test
    void getCardBalance_AccessDenied_Fail(){
        Long cardId = 1L;
        Long ownerId = 1L;
        Long wrongUserId = 2L;

        User owner = new User();
        owner.setId(ownerId);

        Card card = new Card();
        card.setId(cardId);
        card.setOwner(owner);
        card.setBalance(new BigDecimal("500.00"));

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> cardService.getCardBalance(cardId, wrongUserId));

        assertEquals("You don't own this card", exception.getMessage());
        verify(cardRepository).findById(cardId);
    }
    @Test
    void checkAndUpdateExpiredStatus_UpdatesCards() {
        Card activeCard = new Card();
        activeCard.setStatus(Card.CardStatus.ACTIVE);
        activeCard.setExpirationDate(LocalDate.now().minusDays(1));

        when(cardRepository.findAllByExpirationDateBeforeAndStatusNot(any(), any()))
                .thenReturn(List.of(activeCard));

        cardService.checkAndUpdateExpiredStatus();

        assertEquals(Card.CardStatus.EXPIRED, activeCard.getStatus());
        verify(cardRepository, times(1)).save(activeCard);
    }
}

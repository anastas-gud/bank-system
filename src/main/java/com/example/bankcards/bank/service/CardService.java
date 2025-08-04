package com.example.bankcards.bank.service;

import com.example.bankcards.bank.dto.CardCreateDTO;
import com.example.bankcards.bank.dto.CardDTO;
import com.example.bankcards.bank.entity.Card;
import com.example.bankcards.bank.entity.User;
import com.example.bankcards.bank.exception.BusinessException;
import com.example.bankcards.bank.exception.ResourceNotFoundException;
import com.example.bankcards.bank.repository.CardRepository;
import com.example.bankcards.bank.repository.UserRepository;
import com.example.bankcards.bank.util.CardMasker;
import com.example.bankcards.bank.util.CardUtils;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class CardService {
    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    @Autowired
    public CardService(CardRepository cardRepository, UserRepository userRepository){
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CardDTO createCard(CardCreateDTO cardCreateDTO) {
        User owner = userRepository.findById(cardCreateDTO.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Card card = new Card();
        card.setCardNumber(generateCardNumber());
        card.setOwner(owner);
        card.setExpirationDate(cardCreateDTO.getExpirationDate());
        card.setStatus(Card.CardStatus.ACTIVE);
        card.setBalance(cardCreateDTO.getInitialBalance());

        card = cardRepository.save(card);
        return convertToDTO(card);
    }

    private String generateCardNumber() {
        String number = CardUtils.generateCardNumber();
        while (!CardUtils.isValidLuhn(number)) number=CardUtils.generateCardNumber();
        return number;
    }

    public Page<CardDTO> getAllCards(int page, int size) {
        checkAndUpdateExpiredStatus();
        Pageable pageable = PageRequest.of(page, size);
        return cardRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    @Transactional
    public CardDTO updateCardStatus(Long cardId, Card.CardStatus status) {
        checkAndUpdateExpiredStatus();
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        if (card.getStatus() == Card.CardStatus.EXPIRED && status == Card.CardStatus.ACTIVE) {
            throw new BusinessException("Cannot activate an expired card");
        }

        card.setStatus(status);
        card = cardRepository.save(card);
        return convertToDTO(card);
    }

    @Transactional
    public void deleteCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        if (card.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("Cannot delete card with positive balance");
        }

        cardRepository.delete(card);
    }

    private CardDTO convertToDTO(Card card) {
        return CardDTO.builder()
                .id(card.getId())
                .maskedCardNumber(CardMasker.maskCardNumber(card.getCardNumber()))
                .ownerId(card.getOwner().getId())
                .expirationDate(card.getExpirationDate())
                .status(card.getStatus().name())
                .balance(card.getBalance())
                .build();
    }

    public Page<CardDTO> getUserCards(Long userId, String status, int page, int size) {
        checkAndUpdateExpiredStatus();
        Pageable pageable = PageRequest.of(page, size);

        if (status != null && !status.isEmpty()) {
            Card.CardStatus cardStatus = Card.CardStatus.valueOf(status);
            return cardRepository.findByOwnerIdAndStatus(userId, cardStatus, pageable)
                    .map(this::convertToDTO);
        }

        return cardRepository.findByOwnerId(userId, pageable)
                .map(this::convertToDTO);
    }

    @Transactional
    public CardDTO requestBlockCard(Long cardId, Long userId) {
        checkAndUpdateExpiredStatus();
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        if (!card.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("You don't own this card");
        }

        if (card.getStatus() != Card.CardStatus.ACTIVE) {
            throw new BusinessException("Only active cards can be blocked");
        }

        card.setStatus(Card.CardStatus.BLOCKED);
        card = cardRepository.save(card);
        return convertToDTO(card);
    }

    public BigDecimal getCardBalance(Long cardId, Long userId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        if (!card.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("You don't own this card");
        }

        return card.getBalance();
    }

    public void checkAndUpdateExpiredStatus(){   // либо использовать Scheduler (проверять каждый день)
        LocalDate today = LocalDate.now();

        cardRepository.findAllByExpirationDateBeforeAndStatusNot(
                today,
                Card.CardStatus.EXPIRED
        ).forEach(card -> {
            card.setStatus(Card.CardStatus.EXPIRED);
            cardRepository.save(card);
        });
    }
}

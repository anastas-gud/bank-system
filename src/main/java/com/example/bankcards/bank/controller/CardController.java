package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.dto.CardCreateDTO;
import com.example.bankcards.bank.dto.CardDTO;
import com.example.bankcards.bank.entity.Card;
import com.example.bankcards.bank.service.CardService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cards")
@PreAuthorize("hasRole('ADMIN')")
public class CardController {
    private final CardService cardService;

    @Autowired
    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    public ResponseEntity<CardDTO> createCard(@Valid @RequestBody CardCreateDTO cardCreateDTO) {
        CardDTO cardDTO = cardService.createCard(cardCreateDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(cardDTO);
    }

    @GetMapping
    public ResponseEntity<Page<CardDTO>> getAllCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<CardDTO> cards = cardService.getAllCards(page, size);
        return ResponseEntity.ok(cards);
    }

    @PutMapping("/{cardId}/block")
    public ResponseEntity<CardDTO> blockCard(@PathVariable Long cardId) {
        CardDTO cardDTO = cardService.updateCardStatus(cardId, Card.CardStatus.BLOCKED);
        return ResponseEntity.ok(cardDTO);
    }

    @PutMapping("/{cardId}/active")
    public ResponseEntity<CardDTO> activeCard(@PathVariable Long cardId) {
        CardDTO cardDTO = cardService.updateCardStatus(cardId, Card.CardStatus.ACTIVE);
        return ResponseEntity.ok(cardDTO);
    }

    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long cardId) {
        cardService.deleteCard(cardId);
        return ResponseEntity.noContent().build();
    }
}

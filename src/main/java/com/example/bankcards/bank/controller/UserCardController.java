package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.dto.CardDTO;
import com.example.bankcards.bank.security.UserDetailsImpl;
import com.example.bankcards.bank.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/user/cards")
@PreAuthorize("hasRole('USER')")
public class UserCardController {
    private final CardService cardService;
    @Autowired
    public UserCardController(CardService cardService){
        this.cardService = cardService;
    }

    @GetMapping
    public ResponseEntity<Page<CardDTO>> getUserCards(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        UserDetailsImpl userDetails = getCurrentUser();
        Page<CardDTO> cards = cardService.getUserCards(userDetails.getId(), status, page, size);
        return ResponseEntity.ok(cards);
    }

    @PostMapping("/{cardId}/request-block")
    public ResponseEntity<CardDTO> requestBlockCard(@PathVariable Long cardId) {
        UserDetailsImpl userDetails = getCurrentUser();
        CardDTO cardDTO = cardService.requestBlockCard(cardId, userDetails.getId());
        return ResponseEntity.ok(cardDTO);
    }

    @GetMapping("/{cardId}/balance")
    public ResponseEntity<BigDecimal> getCardBalance(@PathVariable Long cardId) {
        UserDetailsImpl userDetails = getCurrentUser();
        BigDecimal balance = cardService.getCardBalance(cardId, userDetails.getId());
        return ResponseEntity.ok(balance);
    }

    private UserDetailsImpl getCurrentUser() {
        return (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}

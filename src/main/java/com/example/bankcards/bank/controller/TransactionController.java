package com.example.bankcards.bank.controller;

import com.example.bankcards.bank.dto.TransactionDTO;
import com.example.bankcards.bank.security.UserDetailsImpl;
import com.example.bankcards.bank.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
@PreAuthorize("hasRole('USER')")
public class TransactionController {
    private final TransactionService transactionService;
    @Autowired
    public TransactionController(TransactionService transactionService){
        this.transactionService = transactionService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionDTO> transferBetweenCards(
            @Valid @RequestBody TransactionDTO request) {

        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        TransactionDTO transactionDTO = transactionService.transferBetweenCards(request, userDetails.getId());
        return ResponseEntity.ok(transactionDTO);
    }
}
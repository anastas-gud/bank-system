package com.example.bankcards.bank.repository;

import com.example.bankcards.bank.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // Получение транзакций по карте (источник или цель)
    @Query("SELECT t FROM Transaction t " +
            "WHERE t.sourceCard.id = :cardId OR t.targetCard.id = :cardId")
    Page<Transaction> findByCardId(@Param("cardId") Long cardId, Pageable pageable);

    // Получение транзакций пользователя
    @Query("SELECT t FROM Transaction t " +
            "WHERE t.sourceCard.owner.id = :userId OR t.targetCard.owner.id = :userId")
    Page<Transaction> findByUserId(@Param("userId") Long userId, Pageable pageable);

    // Получение транзакций за период
    List<Transaction> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
}

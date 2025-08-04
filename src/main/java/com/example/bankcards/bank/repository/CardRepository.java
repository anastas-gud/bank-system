package com.example.bankcards.bank.repository;

import com.example.bankcards.bank.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    Page<Card> findAll(Pageable pageable);
    Page<Card> findByOwnerId(Long ownerId, Pageable pageable);
    Page<Card> findByOwnerIdAndStatus(Long ownerId, Card.CardStatus status, Pageable pageable);
    List<Card> findAllByExpirationDateBeforeAndStatusNot(
            LocalDate date,
            Card.CardStatus status
    );
    Optional<Card> findByCardNumber(String cardNumber);
    // Проверка принадлежности карты пользователю
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END " +
            "FROM Card c WHERE c.id = :cardId AND c.owner.id = :userId")
    boolean existsByIdAndOwnerId(@Param("cardId") Long cardId, @Param("userId") Long userId);

//    // Поиск просроченных карт
//    List<Card> findByExpirationDateBeforeAndStatusNot(
//            @Param("currentDate") LocalDate currentDate,
//            @Param("status") Card.CardStatus status
//    );
}

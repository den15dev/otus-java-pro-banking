package dev.den15.banking.infrastructure.repository;

import dev.den15.banking.domain.card.entity.Card;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {

    boolean existsByNumber(String number);

    @Query(
            value = "SELECT nextval('card_number_seq')",
            nativeQuery = true
    )
    Long getNextCardNumber();

    List<Card> findByAccountId(Long accountId);

    @EntityGraph(attributePaths = "account")
    List<Card> findByAccountCustomerId(Long customerId);
}
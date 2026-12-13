package dev.den15.banking.infrastructure.repository;

import dev.den15.banking.domain.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByPublicId(String publicId);

    Optional<Transaction> findByIdempotencyKey(UUID idempotencyKey);
}

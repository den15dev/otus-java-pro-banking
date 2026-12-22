package dev.den15.banking.infrastructure.repository;

import dev.den15.banking.domain.transaction.entity.LedgerEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface LedgerEntryRepository
        extends JpaRepository<LedgerEntry, Long> {

    @EntityGraph(attributePaths = "transaction")
    Optional<LedgerEntry> findByIdAndAccountCustomerId(
            Long id,
            Long customerId
    );


    @Query(
        value = """
            SELECT le
            FROM LedgerEntry le
            JOIN FETCH le.transaction
            WHERE le.account.id = :accountId
              AND (:incoming = false OR le.amount > 0)
              AND (:outgoing = false OR le.amount < 0)
              AND (CAST(:from AS Instant) IS NULL OR le.createdAt >= :from)
              AND (CAST(:to AS Instant) IS NULL OR le.createdAt < :to)
            """,
        countQuery = """
            SELECT COUNT(le)
            FROM LedgerEntry le
            WHERE le.account.id = :accountId
              AND (:incoming = false OR le.amount > 0)
              AND (:outgoing = false OR le.amount < 0)
              AND (CAST(:from AS Instant) IS NULL OR le.createdAt >= :from)
              AND (CAST(:to AS Instant) IS NULL OR le.createdAt < :to)
            """
    )
    Page<LedgerEntry> findOperations(
            @Param("accountId") Long accountId,
            @Param("incoming") boolean incoming,
            @Param("outgoing") boolean outgoing,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable
    );
}

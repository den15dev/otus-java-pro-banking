package dev.den15.banking.infrastructure.repository;

import dev.den15.banking.domain.transaction.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository
        extends JpaRepository<LedgerEntry, Long> {
}

package dev.den15.banking.domain.operation.service;

import dev.den15.banking.domain.account.exception.AccountNotFoundException;
import dev.den15.banking.domain.common.dto.PaginationMeta;
import dev.den15.banking.domain.operation.dto.OperationFilter;
import dev.den15.banking.domain.operation.dto.OperationSummaryDTO;
import dev.den15.banking.domain.operation.dto.OperationsOutputDTO;
import dev.den15.banking.domain.operation.enums.OperationDirection;
import dev.den15.banking.domain.operation.exception.InvalidDateRangeException;
import dev.den15.banking.domain.operation.exception.OperationNotFoundException;
import dev.den15.banking.domain.transaction.entity.LedgerEntry;
import dev.den15.banking.domain.transaction.entity.Transaction;
import dev.den15.banking.infrastructure.repository.AccountRepository;
import dev.den15.banking.infrastructure.repository.LedgerEntryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

@Service
public class OperationService {

    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    private static final ZoneId BANK_ZONE = ZoneId.of("Europe/Moscow");


    public OperationService(
            AccountRepository accountRepository,
            LedgerEntryRepository ledgerEntryRepository
    ) {
        this.accountRepository = accountRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }


    public LedgerEntry findOperationById(Long id, Long customerId) {
        return ledgerEntryRepository.findByIdAndAccountCustomerId(id, customerId)
                .orElseThrow(() -> new OperationNotFoundException(id));
    }


    @Transactional(readOnly = true)
    public OperationsOutputDTO getOperations(
            Long customerId,
            Long accountId,
            OperationFilter filter
    ) {
        if (!accountRepository.existsByIdAndCustomerId(
                accountId, customerId
        )) {
            throw new AccountNotFoundException(accountId);
        }

        if (filter.from() != null
                && filter.to() != null
                && filter.from().isAfter(filter.to())) {

            throw new InvalidDateRangeException();
        }

        Instant from = filter.from() != null
                ? filter.from()
                    .atStartOfDay(BANK_ZONE).toInstant()
                : null;

        Instant to = filter.to() != null
                ? filter.to()
                    .plusDays(1).atStartOfDay(BANK_ZONE).toInstant()
                : null;

        Pageable pageable = PageRequest.of(
                filter.page(),
                filter.size(),
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        boolean incoming =
                filter.direction() == OperationDirection.INCOMING;

        boolean outgoing =
                filter.direction() == OperationDirection.OUTGOING;

        Page<LedgerEntry> result =
                ledgerEntryRepository.findOperations(
                        accountId,
                        incoming,
                        outgoing,
                        from,
                        to,
                        pageable
                );

        List<OperationSummaryDTO> items = result
                .map(this::toOperationDTO)
                .getContent();

        PaginationMeta meta = new PaginationMeta(
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );

        return new OperationsOutputDTO(items, meta);
    }


    private OperationSummaryDTO toOperationDTO(
            LedgerEntry entry
    ) {
        Transaction transaction = entry.getTransaction();

        return new OperationSummaryDTO(
                transaction.getId(),
                transaction.getType(),
                entry.getAmount(),
                entry.getCurrency(),
                transaction.getSender() != null
                        ? transaction.getSender().getMaskedName()
                        : null,
                transaction.getRecipient() != null
                        ? transaction.getRecipient().getMaskedName()
                        : null,
                entry.getCreatedAt()
        );
    }
}
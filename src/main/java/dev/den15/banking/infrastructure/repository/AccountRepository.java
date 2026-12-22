package dev.den15.banking.infrastructure.repository;

import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.transaction.entity.TransactionParty;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByNumber(String number);


    boolean existsByCustomerIdAndCurrency(
            Long customerId,
            Currency currency
    );


    boolean existsByIdAndCustomerId(
            Long id,
            Long customerId
    );


    @Query(
            value = "SELECT nextval('account_number_seq')",
            nativeQuery = true
    )
    long getNextAccountNumber();


    List<Account> findByCustomerId(Long customerId);


    Optional<Account> findByIdAndCustomerId(
            Long id,
            Long customerId
    );


    @Query("""
        SELECT a.id FROM Account a
        WHERE a.customer.id = :customerId
          AND a.currency = :currency
        """)
    Optional<Long> findIdByCustomerIdAndCurrency(
            @Param("customerId") Long customerId,
            @Param("currency") Currency currency
    );


    @Query("""
        SELECT a.id FROM Account a
        WHERE a.number = :number
        """)
    Optional<Long> findIdByNumber(
            @Param("number") String number
    );


    @Query("""
        SELECT c.account.id FROM Card c
        WHERE c.number = :number
            AND c.status = ACTIVE
    """)
    Optional<Long> findIdByCardNumber(
            @Param("number") String number
    );


    @Query("""
        SELECT a.id FROM Account a
        WHERE a.customer.phone = :phone
          AND a.currency = :currency
    """)
    Optional<Long> findIdByPhoneAndCurrency(
            @Param("phone") String phone,
            @Param("currency") Currency currency
    );


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findForUpdateByCustomerIdAndCurrency(
            Long customerId,
            Currency currency
    );


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findForUpdateById(Long id);


    @Query("""
        SELECT new dev.den15.banking.domain.transaction.entity.TransactionParty(
                u.firstName,
                u.middleName,
                u.lastName
            )
        FROM Account a
        JOIN a.customer c
        JOIN c.user u
        WHERE a.id = :accountId
        """)
    TransactionParty findRecipientByAccountId(
            @Param("accountId") Long accountId
    );
}
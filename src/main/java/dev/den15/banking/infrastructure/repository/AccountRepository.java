package dev.den15.banking.infrastructure.repository;

import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.customer.entity.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByNumber(String number);


    boolean existsByCustomerIdAndCurrency(Long customerId, Currency currency);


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


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findForUpdateByCustomerIdAndCurrency(
            Long customerId,
            Currency currency
    );

    List<Account> customer(Customer customer);
}
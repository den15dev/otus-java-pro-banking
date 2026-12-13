package dev.den15.banking.domain.account.service;

import dev.den15.banking.domain.account.dto.AccountCreateInputDTO;
import dev.den15.banking.domain.account.dto.AccountCreateOutputDTO;
import dev.den15.banking.domain.account.entity.Account;
import dev.den15.banking.domain.account.exception.AccountAlreadyExistsException;
import dev.den15.banking.domain.common.enums.Currency;
import dev.den15.banking.domain.customer.entity.Customer;
import dev.den15.banking.domain.customer.exception.CustomerNotFoundException;
import dev.den15.banking.infrastructure.repository.AccountRepository;
import dev.den15.banking.infrastructure.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private static final String ACCOUNT_TYPE = "40817";

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository
    ) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }


    public List<Account> findAccounts(Long customerId) {
        customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        return accountRepository.findByCustomerId(customerId);
    }


    public AccountCreateOutputDTO createAccount(AccountCreateInputDTO domainDTO) {
        Customer customer = customerRepository.findById(domainDTO.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(domainDTO.customerId()));

        if (accountRepository.existsByCustomerIdAndCurrency(
                domainDTO.customerId(),
                domainDTO.currency()
        )) {
            throw new AccountAlreadyExistsException(domainDTO.currency());
        }

        String number = generateAccountNumber(domainDTO.currency());

        Account account = new Account(
                customer,
                number,
                domainDTO.currency()
        );

        Account savedAccount = accountRepository.save(account);

        return new AccountCreateOutputDTO(
                savedAccount.getId(),
                savedAccount.getNumber(),
                savedAccount.getCurrency()
        );
    }


    private String generateAccountNumber(Currency currency) {
        long sequence = accountRepository.getNextAccountNumber();

        return ACCOUNT_TYPE
                + currency.getAccountCode()
                + String.format(Locale.ROOT, "%012d", sequence);
    }
}

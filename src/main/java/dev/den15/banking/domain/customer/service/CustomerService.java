package dev.den15.banking.domain.customer.service;

import dev.den15.banking.domain.customer.entity.Customer;
import dev.den15.banking.domain.customer.exception.CustomerNotFoundException;
import dev.den15.banking.infrastructure.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(
            CustomerRepository customerRepository
    ) {
        this.customerRepository = customerRepository;
    }

    public Customer getCustomerWithUserById(Long id) {
        return customerRepository.findWithUserById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }
}

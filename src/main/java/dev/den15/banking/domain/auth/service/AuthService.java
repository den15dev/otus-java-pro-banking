package dev.den15.banking.domain.auth.service;

import dev.den15.banking.domain.customer.dto.CustomerCreateInputDTO;
import dev.den15.banking.domain.customer.dto.CustomerCreateOutputDTO;
import dev.den15.banking.domain.customer.entity.Customer;
import dev.den15.banking.domain.customer.exception.PhoneAlreadyExistsException;
import dev.den15.banking.domain.user.dto.UserCreateInputDTO;
import dev.den15.banking.domain.user.entity.User;
import dev.den15.banking.domain.user.service.UserService;
import dev.den15.banking.infrastructure.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserService userService;
    private final CustomerRepository customerRepository;

    public AuthService(
            UserService userService,
            CustomerRepository customerRepository
    ) {
        this.userService = userService;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerCreateOutputDTO createCustomerWithUser(
            UserCreateInputDTO userDomainDTO,
            CustomerCreateInputDTO customerDomainDTO
    ) {
        if (customerRepository.existsByPhone(customerDomainDTO.phone())) {
            throw new PhoneAlreadyExistsException();
        }

        User savedUser = userService.saveUser(userDomainDTO);

        Customer customer = new Customer(
                savedUser,
                customerDomainDTO.phone(),
                customerDomainDTO.address()
        );

        Customer savedCustomer = customerRepository.save(customer);

        return new CustomerCreateOutputDTO(
                savedCustomer.getId(),
                savedUser.getId()
        );
    }
}

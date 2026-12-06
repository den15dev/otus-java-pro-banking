package dev.den15.banking.domain.auth.service;

import dev.den15.banking.domain.customer.dto.CustomerCreateInputDTO;
import dev.den15.banking.domain.customer.dto.CustomerCreateOutputDTO;
import dev.den15.banking.domain.customer.entity.Customer;
import dev.den15.banking.domain.customer.exception.PhoneAlreadyExistsException;
import dev.den15.banking.domain.user.dto.UserCreateInputDTO;
import dev.den15.banking.domain.user.entity.User;
import dev.den15.banking.domain.user.exception.EmailAlreadyExistsException;
import dev.den15.banking.domain.user.service.UserService;
import dev.den15.banking.infrastructure.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    void createCustomerWithUser_shouldCreateCustomerAndUser() {
        UserCreateInputDTO userInput = createUserInput();
        CustomerCreateInputDTO customerInput = createCustomerInput();

        User savedUser = mock(User.class);
        when(savedUser.getId()).thenReturn(1L);

        Customer savedCustomer = mock(Customer.class);
        when(savedCustomer.getId()).thenReturn(10L);

        when(customerRepository.existsByPhone(customerInput.phone()))
                .thenReturn(false);

        when(userService.saveUser(userInput))
                .thenReturn(savedUser);

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(savedCustomer);

        CustomerCreateOutputDTO result =
                authService.createCustomerWithUser(
                        userInput,
                        customerInput
                );

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals(1L, result.userId());

        ArgumentCaptor<Customer> captor =
                ArgumentCaptor.forClass(Customer.class);

        verify(userService).saveUser(userInput);
        verify(customerRepository).save(captor.capture());

        Customer customer = captor.getValue();

        assertAll(
                () -> assertSame(savedUser, customer.getUser()),
                () -> assertEquals(customerInput.phone(), customer.getPhone()),
                () -> assertEquals(customerInput.address(), customer.getAddress())
        );
    }

    @Test
    void createCustomerWithUser_shouldThrowException_whenPhoneAlreadyExists() {
        UserCreateInputDTO userInput = createUserInput();
        CustomerCreateInputDTO customerInput = createCustomerInput();

        when(customerRepository.existsByPhone(customerInput.phone()))
                .thenReturn(true);

        assertThrows(
                PhoneAlreadyExistsException.class,
                () -> authService.createCustomerWithUser(
                        userInput,
                        customerInput
                )
        );

        verifyNoInteractions(userService);
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomerWithUser_shouldThrowException_whenEmailAlreadyExists() {
        UserCreateInputDTO userInput = createUserInput();
        CustomerCreateInputDTO customerInput = createCustomerInput();

        when(customerRepository.existsByPhone(customerInput.phone()))
                .thenReturn(false);

        when(userService.saveUser(userInput))
                .thenThrow(new EmailAlreadyExistsException());

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.createCustomerWithUser(
                        userInput,
                        customerInput
                )
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }


    private UserCreateInputDTO createUserInput() {
        return new UserCreateInputDTO(
                "test@example.com",
                "password123",
                "Иван",
                "Сергеевич",
                "Петров"
        );
    }

    private CustomerCreateInputDTO createCustomerInput() {
        return new CustomerCreateInputDTO(
                "+79991234567",
                "Москва, проспект Мира, 10"
        );
    }
}


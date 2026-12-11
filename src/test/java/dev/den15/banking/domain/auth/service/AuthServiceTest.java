package dev.den15.banking.domain.auth.service;

import dev.den15.banking.config.JwtProperties;
import dev.den15.banking.domain.auth.dto.RegisterOutputDTO;
import dev.den15.banking.domain.auth.exception.InvalidCredentialsException;
import dev.den15.banking.domain.customer.dto.CustomerCreateInputDTO;
import dev.den15.banking.domain.customer.entity.Customer;
import dev.den15.banking.domain.customer.exception.PhoneAlreadyExistsException;
import dev.den15.banking.domain.user.dto.UserCreateInputDTO;
import dev.den15.banking.domain.user.entity.User;
import dev.den15.banking.domain.user.enums.UserRole;
import dev.den15.banking.domain.user.exception.EmailAlreadyExistsException;
import dev.den15.banking.domain.user.service.UserService;
import dev.den15.banking.infrastructure.repository.CustomerRepository;
import dev.den15.banking.infrastructure.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private JwtProperties jwtProperties;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtEncoder jwtEncoder;

    private static final Duration TOKEN_EXPIRATION = Duration.ofMinutes(30);
    private static final String ACCESS_TOKEN = "test-access-token";
    private static final String EMAIL = "test@example.com";
    private static final String PASSWORD = "password123";
    private static final String PASSWORD_HASH = "test-password-hash";

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldCreateCustomerAndUser() {
        UserCreateInputDTO userInput = createUserInput();
        CustomerCreateInputDTO customerInput = createCustomerInput();

        User savedUser = mock(User.class);
        when(savedUser.getId()).thenReturn(1L);
        when(savedUser.getRole()).thenReturn(UserRole.USER);

        Customer savedCustomer = mock(Customer.class);
        when(savedCustomer.getId()).thenReturn(10L);

        when(customerRepository.existsByPhone(customerInput.phone()))
                .thenReturn(false);

        when(userService.saveUser(userInput))
                .thenReturn(savedUser);

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(savedCustomer);

        stubJwtEncoder();

        RegisterOutputDTO result =
                authService.register(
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

        verify(customerRepository).existsByPhone(customerInput.phone());
        assertJwtClaims(1L, UserRole.USER, 10L);

        assertAll(
                () -> assertSame(savedUser, customer.getUser()),
                () -> assertEquals(customerInput.phone(), customer.getPhone()),
                () -> assertEquals(customerInput.address(), customer.getAddress())
        );
    }

    @Test
    void register_shouldThrowException_whenPhoneAlreadyExists() {
        UserCreateInputDTO userInput = createUserInput();
        CustomerCreateInputDTO customerInput = createCustomerInput();

        when(customerRepository.existsByPhone(customerInput.phone()))
                .thenReturn(true);

        assertThrows(
                PhoneAlreadyExistsException.class,
                () -> authService.register(
                        userInput,
                        customerInput
                )
        );

        verifyNoInteractions(userService, jwtEncoder);
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void register_shouldThrowException_whenEmailAlreadyExists() {
        UserCreateInputDTO userInput = createUserInput();
        CustomerCreateInputDTO customerInput = createCustomerInput();

        when(customerRepository.existsByPhone(customerInput.phone()))
                .thenReturn(false);

        when(userService.saveUser(userInput))
                .thenThrow(new EmailAlreadyExistsException());

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(
                        userInput,
                        customerInput
                )
        );

        verify(customerRepository, never()).save(any(Customer.class));
        verifyNoInteractions(jwtEncoder);
    }

    @Test
    void login_shouldReturnAccessToken_whenCredentialsAreValid() {
        stubValidCredentials(UserRole.USER);

        Customer customer = mock(Customer.class);
        when(customer.getId()).thenReturn(10L);
        when(customerRepository.findByUser_Id(1L))
                .thenReturn(Optional.of(customer));
        stubJwtEncoder();

        String result = authService.login(EMAIL, PASSWORD);

        assertEquals(ACCESS_TOKEN, result);
        verify(passwordEncoder).matches(PASSWORD, PASSWORD_HASH);
        verify(customerRepository).findByUser_Id(1L);
        assertJwtClaims(1L, UserRole.USER, 10L);
    }

    @Test
    void login_shouldReturnAccessTokenWithoutCustomerId_whenCustomerDoesNotExist() {
        stubValidCredentials(UserRole.ADMIN);
        when(customerRepository.findByUser_Id(1L))
                .thenReturn(Optional.empty());
        stubJwtEncoder();

        String result = authService.login(EMAIL, PASSWORD);

        assertEquals(ACCESS_TOKEN, result);
        assertJwtClaims(1L, UserRole.ADMIN, null);
    }

    @Test
    void login_shouldThrowException_whenEmailDoesNotExist() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(EMAIL, PASSWORD));

        verifyNoInteractions(passwordEncoder, customerRepository, jwtEncoder);
    }

    @Test
    void login_shouldThrowException_whenPasswordIsInvalid() {
        User user = mock(User.class);
        when(user.getPasswordHash()).thenReturn(PASSWORD_HASH);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(EMAIL, PASSWORD));

        verifyNoInteractions(customerRepository, jwtEncoder);
    }

    private void stubValidCredentials(UserRole role) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(user.getRole()).thenReturn(role);
        when(user.getPasswordHash()).thenReturn(PASSWORD_HASH);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);
    }

    private void stubJwtEncoder() {
        when(jwtProperties.expiration()).thenReturn(TOKEN_EXPIRATION);
        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn(ACCESS_TOKEN);
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);
    }

    private void assertJwtClaims(Long userId, UserRole role, Long customerId) {
        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtEncoder).encode(captor.capture());

        JwtEncoderParameters parameters = captor.getValue();
        JwtClaimsSet claims = parameters.getClaims();

        assertAll(
                () -> assertEquals(MacAlgorithm.HS256, parameters.getJwsHeader().getAlgorithm()),
                () -> assertEquals(userId.toString(), claims.getSubject()),
                () -> assertEquals(role.name(), claims.getClaimAsString("role")),
                () -> assertNotNull(claims.getIssuedAt()),
                () -> assertNotNull(claims.getExpiresAt()),
                () -> assertEquals(TOKEN_EXPIRATION,
                        Duration.between(claims.getIssuedAt(), claims.getExpiresAt()))
        );

        if (customerId == null) {
            assertFalse(claims.getClaims().containsKey("customerId"));
        } else {
            assertEquals(customerId, claims.getClaims().get("customerId"));
        }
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


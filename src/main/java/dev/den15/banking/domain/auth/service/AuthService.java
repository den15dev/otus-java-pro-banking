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
import dev.den15.banking.domain.user.service.UserService;
import dev.den15.banking.infrastructure.repository.CustomerRepository;
import dev.den15.banking.infrastructure.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {
    private final UserService userService;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;


    public AuthService(
            UserService userService,
            CustomerRepository customerRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            JwtProperties jwtProperties
    ) {
        this.userService = userService;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
    }


    @Transactional
    public RegisterOutputDTO register(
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

        String accessToken = getAccessToken(
                savedUser.getId(),
                savedUser.getRole(),
                savedCustomer.getId()
        );

        return new RegisterOutputDTO(
                savedCustomer.getId(),
                savedUser.getId(),
                accessToken,
                jwtProperties.expiration().toSeconds()
        );
    }


    public String login(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        Long customerId = customerRepository
                .findByUser_Id(user.getId())
                .map(customer -> customer.getId())
                .orElse(null);

        return getAccessToken(
                user.getId(),
                user.getRole(),
                customerId
        );
    }


    private String getAccessToken(
            Long userId,
            UserRole userRole,
            Long customerId
    ) {
        Instant now = Instant.now();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(userId.toString())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.expiration()))
                .claim("role", userRole.name());

        if (customerId != null) {
            claims.claim("customerId", customerId);
        }

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(
                        header,
                        claims.build()
                )
        ).getTokenValue();
    }
}

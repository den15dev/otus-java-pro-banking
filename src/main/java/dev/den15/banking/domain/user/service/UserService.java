package dev.den15.banking.domain.user.service;

import dev.den15.banking.domain.user.dto.UserCreateInputDTO;
import dev.den15.banking.domain.user.dto.UserCreateOutputDTO;
import dev.den15.banking.domain.user.dto.UserUpdateInputDTO;
import dev.den15.banking.domain.user.entity.User;
import dev.den15.banking.domain.user.exception.EmailAlreadyExistsException;
import dev.den15.banking.domain.user.exception.UserNotFoundException;
import dev.den15.banking.infrastructure.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    public UserCreateOutputDTO createUser(UserCreateInputDTO domainDTO) {
        User savedUser = saveUser(domainDTO);

        return new UserCreateOutputDTO(
                savedUser.getId()
        );
    }

    public User saveUser(UserCreateInputDTO domainDTO) {
        if (userRepository.existsByEmail(domainDTO.email())) {
            throw new EmailAlreadyExistsException();
        }

        String passwordHash = passwordEncoder.encode(
                domainDTO.password()
        );

        User user = new User(
                domainDTO.email(),
                passwordHash,
                domainDTO.firstName(),
                domainDTO.middleName(),
                domainDTO.lastName()
        );

        return userRepository.save(user);
    }

    @Transactional
    public void updateUser(Long id, UserUpdateInputDTO domainDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (userRepository.existsByEmailAndIdNot(domainDTO.email(), id)) {
            throw new EmailAlreadyExistsException();
        }

        user.setEmail(domainDTO.email());
        user.setFirstName(domainDTO.firstName());
        user.setMiddleName(domainDTO.middleName());
        user.setLastName(domainDTO.lastName());
    }
}

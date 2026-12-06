package dev.den15.banking.domain.user.service;

import dev.den15.banking.domain.user.dto.UserCreateInputDTO;
import dev.den15.banking.domain.user.dto.UserCreateOutputDTO;
import dev.den15.banking.domain.user.dto.UserUpdateInputDTO;
import dev.den15.banking.domain.user.entity.User;
import dev.den15.banking.domain.user.exception.EmailAlreadyExistsException;
import dev.den15.banking.domain.user.exception.UserNotFoundException;
import dev.den15.banking.infrastructure.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void getUserById_shouldReturnUser_whenUserExists() {
        Long id = 1L;
        User user = createTestUser();

        when(userRepository.findById(id))
                .thenReturn(Optional.of(user));

        User result = userService.getUserById(id);

        assertSame(user, result);
    }

    @Test
    void getUserById_shouldThrowException_whenUserNotFound() {
        Long id = 999L;

        when(userRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(id)
        );
    }

    @Test
    void createUser_shouldReturnCreatedUserId() {
        UserCreateInputDTO input = createUserInput();

        User savedUser = mock(User.class);
        when(savedUser.getId()).thenReturn(1L);

        when(userRepository.existsByEmail(input.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(input.password()))
                .thenReturn("hashed-password");

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        UserCreateOutputDTO result =
                userService.createUser(input);

        assertNotNull(result);
        assertEquals(1L, result.id());
    }

    @Test
    void saveUser_shouldEncodePasswordAndSaveUser() {
        UserCreateInputDTO input = createUserInput();
        String passwordHash = "hashed-password";

        when(userRepository.existsByEmail(input.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(input.password()))
                .thenReturn(passwordHash);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.saveUser(input);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());
        verify(passwordEncoder).encode(input.password());

        User savedUser = captor.getValue();

        assertAll(
                () -> assertEquals(input.email(), savedUser.getEmail()),
                () -> assertEquals(passwordHash, savedUser.getPasswordHash()),
                () -> assertEquals(input.firstName(), savedUser.getFirstName()),
                () -> assertEquals(input.middleName(), savedUser.getMiddleName()),
                () -> assertEquals(input.lastName(), savedUser.getLastName())
        );

        assertSame(savedUser, result);
    }

    @Test
    void saveUser_shouldThrowException_whenEmailAlreadyExists() {
        UserCreateInputDTO input = createUserInput();

        when(userRepository.existsByEmail(input.email()))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.saveUser(input)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void updateUser_shouldUpdateUserFields() {
        Long id = 1L;
        User user = createTestUser();
        UserUpdateInputDTO input = createUpdateInput();

        when(userRepository.findById(id))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByEmailAndIdNot(input.email(), id))
                .thenReturn(false);

        userService.updateUser(id, input);

        assertAll(
                () -> assertEquals(input.email(), user.getEmail()),
                () -> assertEquals(input.firstName(), user.getFirstName()),
                () -> assertEquals(input.middleName(), user.getMiddleName()),
                () -> assertEquals(input.lastName(), user.getLastName()),
                () -> assertEquals("old-password-hash", user.getPasswordHash())
        );
    }

    @Test
    void updateUser_shouldThrowException_whenUserNotFound() {
        Long id = 999L;
        UserUpdateInputDTO input = createUpdateInput();

        when(userRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.updateUser(id, input)
        );

        verify(userRepository, never())
                .existsByEmailAndIdNot(anyString(), anyLong());
    }

    @Test
    void updateUser_shouldThrowException_whenEmailAlreadyExists() {
        Long id = 1L;
        User user = createTestUser();
        UserUpdateInputDTO input = createUpdateInput();

        when(userRepository.findById(id))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByEmailAndIdNot(input.email(), id))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.updateUser(id, input)
        );

        assertAll(
                () -> assertEquals("old@example.com", user.getEmail()),
                () -> assertEquals("Иван", user.getFirstName()),
                () -> assertEquals("Сергеевич", user.getMiddleName()),
                () -> assertEquals("Петров", user.getLastName()),
                () -> assertEquals("old-password-hash", user.getPasswordHash())
        );
    }


    private User createTestUser() {
        return new User(
                "old@example.com",
                "old-password-hash",
                "Иван",
                "Сергеевич",
                "Петров"
        );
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

    private UserUpdateInputDTO createUpdateInput() {
        return new UserUpdateInputDTO(
                "new@example.com",
                "Сергей",
                "Иванович",
                "Сидоров"
        );
    }
}

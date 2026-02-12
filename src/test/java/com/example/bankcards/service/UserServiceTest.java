package com.example.bankcards.service;

import com.example.bankcards.dto.CreateUserRequest;
import com.example.bankcards.dto.UpdateUserRequest;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.UserAlreadyExistsException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder encoder;

    @InjectMocks
    private UserService service;

    private Long userId;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private CreateUserRequest request;
    private UpdateUserRequest updateUserRequest;

    @BeforeEach
    void setUp() {
        userId = 1L;
        email = "xxx@mail.xx";
        password = "12345";
        firstName = "Ivan";
        lastName = "Ivanov";
        request = new CreateUserRequest(email, password, firstName, lastName);
        updateUserRequest = new UpdateUserRequest(password,firstName, lastName);
    }

    @Test
    @DisplayName("Успешная регистрация нового пользователя")
    void registerUser() {
        when(userRepository.existsByEmail(email)).thenReturn(false);
        UserDto result = service.registerUser(request);
        assertThat(result).isNotNull();
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Ошибка при регистрации пользователя - пользователь уже существует")
    void registerUser_whenUserAlreadyExists() {
        when(userRepository.existsByEmail(email)).thenReturn(true);
        assertThatThrownBy(() -> service.registerUser(request))
                .isInstanceOf(UserAlreadyExistsException.class);
    }


    @Test
    @DisplayName("Роль пользователя успешно изменена")
    void updateUserByAdmin() {
        Role newRole = Role.ADMIN;
        User user = new User();
        user.setId(userId);
        user.setEmail(email);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        UserDto result = service.updateUserByAdmin(userId, newRole);
        assertThat(result).isNotNull();
        assertThat(result.role()).isEqualTo(newRole);
        verify(userRepository).findById(userId);
    }

    @Test
    @DisplayName("Успешное обновление пользователя")
    void updateUserByUser() {
        User user = new User();
        user.setId(1L);
        user.setPassword(encoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        UserDto result = service.updateUserByUser(userId, updateUserRequest);
        assertThat(result).isNotNull();
        assertThat(result.firstName()).isEqualTo(firstName);
    }

    @Test
    @DisplayName("Пользователь успешно удалён")
    void deleteUser() {
        User user = new User();
        user.setId(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        service.deleteUser(userId);
        verify(userRepository).delete(user);
    }

    @Test
    @DisplayName("Ошибка при удалении пользователя - не найден по ID")
    void deleteUser_whenUserNotFound(){
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.deleteUser(userId))
                .isInstanceOf(UserNotFoundException.class);
    }
}
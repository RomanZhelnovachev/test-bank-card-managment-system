package com.example.bankcards.controller;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.JwtUtil;
import com.example.bankcards.service.UserDetailsServiceImpl;
import com.example.bankcards.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService service;
    @Mock
    private UserDetailsServiceImpl userDetailsService;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private Authentication authentication;
    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private UserController controller;

    private Long userId;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private List<CardDto> cards;

    @BeforeEach
    void setUp() {
        userId = 1L;
        email = "xxx@mail.xx";
        password = "12345";
        firstName = "Ivan";
        lastName = "Ivanov";
        cards = new ArrayList<>();
    }

    @Test
    @DisplayName("Пользователь успешно зарегистрирован")
    void register() {
        CreateUserRequest request = new CreateUserRequest(email, password, firstName, lastName);
        User user = new User();
        user.setId(1L);
        user.setEmail(email);
        user.setRole(Role.USER);
        UserDetails userDetails = user;
        UserDto userDto = new UserDto(email, firstName, lastName, Role.USER, cards);
        when(service.registerUser(request)).thenReturn(userDto);
        when(userDetailsService.loadUserByUsername(email)).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("test-jwt-token");
        AuthResponse result = controller.register(request, response);
        assertThat(result).isNotNull();
        assertThat(result.token()).isEqualTo("test-jwt-token");
        assertThat(result.role()).isEqualTo("USER");
        verify(service).registerUser(request);
        verify(userDetailsService).loadUserByUsername(email);
        verify(jwtUtil).generateToken(userDetails);
    }

    @Test
    @DisplayName("Роль пользователя успешно изменена")
    void updateRole() {
        UpdateRoleRequest request = new UpdateRoleRequest(Role.ADMIN);
        UserDto userDto = new UserDto(email, firstName, lastName, Role.ADMIN, cards);
        when(service.updateUserByAdmin(userId, Role.ADMIN)).thenReturn(userDto);
        UserDto result = controller.updateRole(userId, request);
        assertThat(result).isNotNull();
        assertThat(result.role()).isEqualTo(Role.ADMIN);
        verify(service).updateUserByAdmin(userId, Role.ADMIN);
    }

    @Test
    @DisplayName("Данные пользователя успешно изменены")
    void updateUser() {
        UpdateUserRequest request = new UpdateUserRequest(password, firstName, lastName);
        UserDto userDto = new UserDto(email, firstName, lastName, Role.USER, cards);
        User user = new User();
        user.setId(userId);
        when(authentication.getPrincipal()).thenReturn(user);
        when(service.updateUserByUser(userId, request)).thenReturn(userDto);
        UserDto result = controller.updateUser(authentication, request);
        assertThat(result).isNotNull();
        assertThat(result.firstName()).isEqualTo(firstName);
        assertThat(result.lastName()).isEqualTo(lastName);
        verify(service).updateUserByUser(userId, request);
    }

    @Test
    @DisplayName("Пользователь успешно удалён")
    void deleteUser() {
        controller.deleteUser(userId);
        verify(service).deleteUser(userId);
    }
}
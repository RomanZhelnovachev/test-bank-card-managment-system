package com.example.bankcards.controller;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.JwtUtil;
import com.example.bankcards.service.UserDetailsServiceImpl;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService service;
    private final UserDetailsServiceImpl userDetailsService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "Регистрация пользователей",
            description = "Выполняет регистрацию пользователей, создавая пользователя в базе данных. По умолчанию выставляется роль - пользователь",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Пользователь успешно зарегистрирован"),
                    @ApiResponse(responseCode = "409", description = "Пользователь с таким email уже зарегистрирован"),
                    @ApiResponse(responseCode = "400", description = "Некорректные данные запроса")
            })
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody
                                                 CreateUserRequest request,
                                                 HttpServletResponse response) {
        service.registerUser(request);
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());
        String token = jwtUtil.generateToken(userDetails);
        String role = ((User) userDetails).getRole().name();
        ResponseCookie jwtCookie = ResponseCookie.from("jwt", token)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(1))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, jwtCookie.toString());
        return new AuthResponse(token, role);
    }

    @Operation(summary = "Постраничный список всех пользователей",
            description = "Выдаёт постраничный список всех пользователей. Доступно только администраторам",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Список успешно получен"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции"),
                    @ApiResponse(responseCode = "400", description = "Некорректные параметры пагинации")
            })
    @GetMapping("/users")
    public PageableUserResponse getAllUsers(@Valid @ParameterObject
                                            Pageable pageable) {
        return service.getAllUsers(pageable);
    }

    @Operation(summary = "Изменение роли пользователя",
            description = "Изменяет роль пользователя. Доступно только администраторам",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Роль пользователя успешно изменена"),
                    @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции"),
                    @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса")
            })
    @PatchMapping("/users/{userId}/role")
    public UserDto updateRole(@PathVariable Long userId, @Valid @RequestBody UpdateRoleRequest request) {
        return service.updateUserByAdmin(userId, request.role());
    }

    @Operation(summary = "Изменение данных пользователя",
            description = "Даёт возможность изменить пароль, имя и фамилию. Доступно только самим пользователям",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Данные пользователя успешно изменены"),
                    @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции"),
                    @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса")
            })
    @PatchMapping("/users/profile")
    public UserDto updateUser(Authentication authentication, @Valid @RequestBody UpdateUserRequest request){
        Long userId = getUserId(authentication);
        return  service.updateUserByUser(userId, request);
    }

    @Operation(summary = "Удаление пользователя",
            description = "Удаляет пользователя. Доступно только администраторам",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Пользователь успешно удалён"),
                    @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции")
            })
    @DeleteMapping("/users/{userId}")
    public void deleteUser(@PathVariable Long userId){
        service.deleteUser(userId);
    }

    private Long getUserId(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return user.getId();
    }
}

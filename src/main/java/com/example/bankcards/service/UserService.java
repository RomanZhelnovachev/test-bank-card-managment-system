package com.example.bankcards.service;

import com.example.bankcards.dto.CreateUserRequest;
import com.example.bankcards.dto.PageableUserResponse;
import com.example.bankcards.dto.UpdateUserRequest;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.UserAlreadyExistsException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    @Transactional
    public UserDto registerUser(CreateUserRequest request) {
        String email = request.email();
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException(email);
        }
        User user = new User();
        user.setEmail(email);
        user.setPassword(encoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setRole(Role.USER);
        user.setTimeCreated(LocalDateTime.now());
        userRepository.save(user);
        log.info("Пользователь {} успешно зарегистрирован",
                email);
        return UserMapper.INSTANCE.toUserDto(user);
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(Long userId) {
        User user = findUserById(userId);
        log.info("Пользователь {} успешно найден",
                userId);
        return UserMapper.INSTANCE.toUserDto(user);
    }

    @Transactional(readOnly = true)
    public PageableUserResponse getAllUsers(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        List<UserDto> users = page.getContent()
                .stream()
                .map(UserMapper.INSTANCE::toUserDto)
                .toList();
        log.info("Постраничный список всех пользователей успешно получен администратором");
        return new PageableUserResponse(users,
                page.getTotalElements(),
                page.getTotalPages(),
                page.getSize(),
                page.getNumber(),
                page.isFirst(),
                page.isLast(),
                page.isEmpty());
    }

    @Transactional
    public UserDto updateUserByAdmin(Long userId,
                                     Role role) {
        User user = findUserById(userId);
        user.setRole(role);
        user.setTimeUpdated(LocalDateTime.now());
        log.info("Роль пользователя {} изменена на {}",
                user.getEmail(),
                role);
        return UserMapper.INSTANCE.toUserDto(user);
    }

    @Transactional
    public UserDto updateUserByUser(Long userId,
                                    UpdateUserRequest request) {
        User user = findUserById(userId);
        user.setPassword(encoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setTimeUpdated(LocalDateTime.now());
        log.info("Пользователь {} успешно обновил свои данные",
                userId);
        return UserMapper.INSTANCE.toUserDto(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = findUserById(userId);
        userRepository.delete(user);
        log.info("Пользователь {} успешно удалён",
                user.getEmail());
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}

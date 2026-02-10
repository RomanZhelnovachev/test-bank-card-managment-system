package com.example.bankcards.dto;

import com.example.bankcards.entity.Role;

import java.util.List;

public record UserDto(String email, String firstName, String lastName, Role role, List<CardDto> cards) {
}

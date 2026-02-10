package com.example.bankcards.dto;

import java.util.List;

public record PageableCardResponse(List<CardDto> cards, long totalElements, int totalPages, int size, int number, boolean first, boolean last, boolean empty) {
}

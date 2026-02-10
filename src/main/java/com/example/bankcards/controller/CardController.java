package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CardController {

    private final CardService service;

    @Operation(summary = "Создание карты",
            description = "Создаёт новую карту",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Карта успешно создана"),
                    @ApiResponse(responseCode = "409", description = "Карта уже существует"),
                    @ApiResponse(responseCode = "400", description = "Некорректные данные запроса")
            })
    @PostMapping("/cards")
    public CardDto createCard(@Valid @RequestBody
                              CreateCardRequest request) {
        return service.createCard(request);
    }
}

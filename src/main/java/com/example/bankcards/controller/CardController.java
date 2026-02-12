package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.PageableCardResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
public class CardController {

    private final CardService service;

    @Operation(summary = "Создание карты",
            description = "Создаёт новую карту, доступно только администраторам",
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

    @Operation(summary = "Блокировка карты",
            description = "Блокирует карту, доступно только администраторам",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Карта успешно заблокирована"),
                    @ApiResponse(responseCode = "404", description = "Карта не найдена"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции")
            })
    @PatchMapping("/cards/{id}/block")
    public void cardBlocking(@PathVariable Long id) {
        service.cardBlocking(id);
    }

    @Operation(summary = "Активация карты",
            description = "Активирует карту, доступно только администраторам",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Карта успешно активирована"),
                    @ApiResponse(responseCode = "404", description = "Карта не найдена"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции"),
                    @ApiResponse(responseCode = "409", description = "Карту невозможно активировать (статус EXPIRED)")
            })
    @PatchMapping("/cards/{id}/activate")
    public void cardActivate(@PathVariable Long id) {
        service.cardActivate(id);
    }

    @Operation(summary = "Постраничный список всех карт",
            description = "Выдаёт постраничный список всех карт, доступно только администраторам",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Список успешно получен"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции"),
                    @ApiResponse(responseCode = "400", description = "Некорректные параметры пагинации")
            })
    @GetMapping("/cards")
    public PageableCardResponse getAllCards(@ParameterObject
                                            Pageable pageable) {
        return service.getAllCards(pageable);
    }

    @Operation(summary = "Удаление карты",
            description = "Удаляет карту, доступно только администраторам",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Карта успешно удалена"),
                    @ApiResponse(responseCode = "404", description = "Карта не найдена"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции")
            })
    @DeleteMapping("/cards/{id}")
    public void deleteCard(@PathVariable Long id) {
        service.deleteCard(id);
    }

    @Operation(
            summary = "Перевод денежных средств между картами",
            description = "Осуществляет перевод указанной суммы между картами пользователя. Доступно только владельцу карт",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Перевод успешно выполнен"),
                    @ApiResponse(responseCode = "400", description = "Некорректные данные или недостаточно средств"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции"),
                    @ApiResponse(responseCode = "404", description = "Одна из карт не найдена")
            })
    @PostMapping("/cards/transfer")
    public void moneyTransfer(Authentication authentication, @Valid @RequestBody
                              TransferRequest request) {
        Long userId = getUserId(authentication);
        service.moneyTransfer(userId, request);
    }

    @Operation(
            summary = "Баланс карты",
            description = "Получить баланс карты. Доступно только владельцу карт",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Баланс успешно получен"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции"),
                    @ApiResponse(responseCode = "404", description = "Карта не найдена")
            })
    @GetMapping("/cards/{cardId}/balance")
    public BigDecimal getBalance(Authentication authentication,
                                 @PathVariable Long cardId) {
        Long userId = getUserId(authentication);
        return service.getBalance(userId,
                cardId);
    }

    @Operation(summary = "Постраничный список всех карт пользователя",
            description = "Выдаёт постраничный список всех карт. Доступно только владельцам карт",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Список успешно получен"),
                    @ApiResponse(responseCode = "403", description = "Недостаточно прав для выполнения операции"),
                    @ApiResponse(responseCode = "400", description = "Некорректные параметры пагинации"),
                    @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
            })
    @GetMapping("/cards/my-cards")
    public PageableCardResponse getAllCardsByUser(Authentication authentication,
                                                  @ParameterObject Pageable pageable) {
        Long userId = getUserId(authentication);
        return service.getAllCardsByUser(userId,
                pageable);
    }

    private Long getUserId(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return user.getId();
    }
}

package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Status;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardControllerTest {

    @Mock
    private CardService service;
    @Mock
    private Authentication authentication;

    @InjectMocks
    private CardController controller;

    @Test
    @DisplayName("Карта успешно создана")
    void createCard() {
        CreateCardRequest request = new CreateCardRequest("1234567890123456", 1L, "01/10");
        CardDto dto = new CardDto("**** **** **** 3456", "Ivan Ivanov", "01/10", Status.ACTIVE, BigDecimal.ZERO);
        when(service.createCard(request)).thenReturn(dto);
        CardDto result = controller.createCard(request);
        assertThat(result).isNotNull();
        verify(service).createCard(request);
    }

    @Test
    @DisplayName("Карта успешно заблокирована")
    void cardBlocking() {
        controller.cardBlocking(1L);
        verify(service).cardBlocking(1L);
    }

    @Test
    @DisplayName("Карта успешно активирована")
    void cardActivate() {
        controller.cardActivate(1L);
        verify(service).cardActivate(1L);
    }

    @Test
    @DisplayName("Карта успешно удалена")
    void deleteCard() {
        controller.deleteCard(1L);
        verify(service).deleteCard(1L);
    }

    @Test
    @DisplayName("Перевод денежных средств успешно завершён")
    void moneyTransfer() {
        TransferRequest request = new TransferRequest("1111222233334444", "5555666677778888", BigDecimal.TEN);
        User user = new User();
        user.setId(1L);
        when(authentication.getPrincipal()).thenReturn(user);
        controller.moneyTransfer(authentication, request);
        verify(service).moneyTransfer(1L, request);
    }
}
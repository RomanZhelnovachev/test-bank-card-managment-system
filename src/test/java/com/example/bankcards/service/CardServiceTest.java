package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Status;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardAlreadyExistsException;
import com.example.bankcards.exception.CardByNumberHashNotFoundException;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.EncryptionService;
import com.example.bankcards.util.CardUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private CardRepository cardRepository;
    @Mock
    private EncryptionService encryptionService;

    @InjectMocks
    private CardService cardService;

    private User user;
    private CreateCardRequest request;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        request = new CreateCardRequest(
                "1234567891234",
                1L,
                "12/29"
        );
    }

    @Test
    @DisplayName("Успешное создание новой карты пользователю")
    void createCard_success() {
        String cardNumber = request.cardNumber();
        String encrypted = "encrypted456";
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(encryptionService.encryptCardNumber(cardNumber)).thenReturn(encrypted);
        when(cardRepository.save(any(Card.class))).thenAnswer(inv -> inv.getArgument(0));
        CardDto result = cardService.createCard(request);
        assertThat(result).isNotNull();
        verify(cardRepository).save(any(Card.class));
        verify(encryptionService).encryptCardNumber(cardNumber);
    }

    @Test
    @DisplayName("Ошибка при создании карты — карта с таким номером уже существует")
    void createCard_whenCardAlreadyExists() {
        String cardNumber = request.cardNumber();
        String hash = CardUtil.getHashCardNumber(cardNumber);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cardRepository.findByCardNumberHash(hash)).thenReturn(Optional.of(new Card()));
        assertThatThrownBy(() -> cardService.createCard(request))
                .isInstanceOf(CardAlreadyExistsException.class);
    }


    @Test
    @DisplayName("Успешная блокировка карты")
    void cardBlocking() {
        Card card = new Card();
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        cardService.cardBlocking(1L);
        assertThat(card.getStatus()).isEqualTo(Status.BLOCKED);
    }

    @Test
    @DisplayName("Ошибка при блокировки карты - карта не найдена")
    void cardBlocking_whenCardNotFound() {
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cardService.cardBlocking(1L))
                .isInstanceOf(CardNotFoundException.class);
    }

    @Test
    @DisplayName("Успешная активация карты")
    void cardActivate() {
        Card card = new Card();
        card.setStatus(Status.BLOCKED);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        cardService.cardActivate(1L);
        assertThat(card.getStatus()).isEqualTo(Status.ACTIVE);
    }

    @Test
    @DisplayName("Ошибка при активации карты - карта не найдена")
    void cardActivate_whenCardNotFound() {
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cardService.cardActivate(1L))
                .isInstanceOf(CardNotFoundException.class);
    }

    @Test
    @DisplayName("Успешное удаление карты")
    void deleteCard() {
        Card card = new Card();
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        cardService.deleteCard(1L);
        verify(cardRepository).delete(card);
    }

    @Test
    @DisplayName("Ошибка при удалении карты - карта не найдена")
    void deleteCard_whenCardNotFound() {
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cardService.deleteCard(1L))
                .isInstanceOf(CardNotFoundException.class);
    }

    @Test
    @DisplayName("Успешный перевод денежных средств")
    void moneyTransfer() {
        TransferRequest request = new TransferRequest("1111222233334444", "5555666677778888", BigDecimal.valueOf(100));
        Card fromCard = new Card();
        fromCard.setBalance(BigDecimal.valueOf(500));
        fromCard.setStatus(Status.ACTIVE);
        fromCard.setUser(user);
        Card toCard = new Card();
        toCard.setBalance(BigDecimal.valueOf(200));
        toCard.setStatus(Status.ACTIVE);
        toCard.setUser(user);
        when(cardRepository.findByCardNumberHash(CardUtil.getHashCardNumber(request.fromCardNumber())))
                .thenReturn(Optional.of(fromCard));
        when(cardRepository.findByCardNumberHash(CardUtil.getHashCardNumber(request.toCardNumber())))
                .thenReturn(Optional.of(toCard));
        cardService.moneyTransfer(user.getId(), request);
        assertThat(fromCard.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(400));
        assertThat(toCard.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(300));
    }

    @Test
    @DisplayName("Ошибка при переводе денежных средств - карта не найдена")
    void moneyTransfer_whenCardNotFound() {
        TransferRequest request = new TransferRequest("1111222233334444", "5555666677778888", BigDecimal.valueOf(100));
        when(cardRepository.findByCardNumberHash(anyString()))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> cardService.moneyTransfer(user.getId(), request))
                .isInstanceOf(CardByNumberHashNotFoundException.class);
    }
}
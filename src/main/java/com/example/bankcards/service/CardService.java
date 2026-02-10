package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.PageableCardResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Status;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.*;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.EncryptionService;
import com.example.bankcards.util.CardUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final EncryptionService encryptionService;

    @Transactional
    public CardDto createCard(CreateCardRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new UserNotFoundException(request.userId()));
        Card card = new Card();
        String cardNumber = request.cardNumber();
        LocalDate validityPeriod = CardUtil.parseValidityPeriod(request.validityPeriod());
        card.setCardNumberEncrypted(encryptionService.encryptCardNumber(cardNumber));
        card.setCardNumberHash(CardUtil.getHashCardNumber(cardNumber));
        card.setLastNumberCard(CardUtil.getLastNumberCard(cardNumber));
        card.setUser(user);
        card.setValidityPeriod(validityPeriod);
        card.setStatus(Status.ACTIVE);
        card.setBalance(BigDecimal.ZERO);
        card.setTimeCreated(LocalDateTime.now());
        cardRepository.save(card);
        return toCardDto(card);
    }

    @Transactional
    public void cardBlocking(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id));
        card.setStatus(Status.BLOCKED);
        card.setTimeUpdated(LocalDateTime.now());
    }

    @Transactional
    public void cardActivate(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id));
        if (card.getStatus() != Status.EXPIRED) {
            card.setStatus(Status.ACTIVE);
            card.setTimeUpdated(LocalDateTime.now());
        } else {
            throw new CardActivateException(id);
        }
    }

    @Transactional(readOnly = true)
    public PageableCardResponse getAllCard(Pageable pageable) {
        Page<Card> page = cardRepository.findAll(pageable);
        List<CardDto> cards = page.getContent()
                .stream()
                .map(this::toCardDto)
                .toList();
        return new PageableCardResponse(cards,
                page.getTotalElements(),
                page.getTotalPages(),
                page.getSize(),
                page.getNumber(),
                page.isFirst(),
                page.isLast(),
                page.isEmpty());
    }

    @Transactional
    public void deleteCard(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id));
        cardRepository.delete(card);
    }

    @Transactional
    public void moneyTransfer(TransferRequest request) {
        Long userId = request.userId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        String fromCurdNumberHash = CardUtil.getHashCardNumber(request.fromCardNumber());
        Card fromCard = cardRepository.findByCardNumberHash(fromCurdNumberHash)
                .orElseThrow(() -> new CardByNumberHashNotFoundException(fromCurdNumberHash));
        String toCurdNumberHash = CardUtil.getHashCardNumber(request.toCardNumber());
        Card toCard = cardRepository.findByCardNumberHash(toCurdNumberHash)
                .orElseThrow(() -> new CardByNumberHashNotFoundException(toCurdNumberHash));
        if (request.amount()
                .compareTo(BigDecimal.ZERO) <= 0) {
            throw new AmountException(request.amount());
        } else if (request.amount()
                .compareTo(fromCard.getBalance()) > 0) {
            throw new InsufficientFundsException(request.amount());
        } else if (fromCard.getStatus() != Status.ACTIVE || toCard.getStatus() != Status.ACTIVE || !fromCard.getUser()
                .getId()
                .equals(userId) || !toCard.getUser()
                .getId()
                .equals(userId)) {
            throw new MoneyTransferException("Операция невозможна");
        } else {
            fromCard.setBalance(fromCard.getBalance()
                    .subtract(request.amount()));
            fromCard.setTimeUpdated(LocalDateTime.now());
            toCard.setBalance(toCard.getBalance()
                    .add(request.amount()));
            toCard.setTimeUpdated(LocalDateTime.now());
        }
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long userId,
                                 Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        if (!card.getUser()
                .getId()
                .equals(userId)) {
            throw new NoAccessRightsException(userId);
        }
        return card.getBalance();
    }

    @Transactional(readOnly = true)
    public PageableCardResponse getAllCardByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        List<Card> cards = cardRepository.findAllCardByUser(user);
        List<CardDto> cardsDto = cards.stream()
                .map(this::toCardDto)
                .toList();
        return new PageableCardResponse(cardsDto,
                cards.size(),
                1,
                cards.size(),
                0,
                true,
                true,
                cards.isEmpty());
    }

    private CardDto toCardDto(Card card) {
        String maskCardNumber = CardUtil.maskCardNumber(card.getLastNumberCard());
        String cardOwner = CardUtil.getCardOwner(card.getUser());
        String validityPeriod = CardUtil.formatValidityPeriod(card.getValidityPeriod());
        Status status = card.getStatus();
        BigDecimal balance = card.getBalance();
        return new CardDto(maskCardNumber,
                cardOwner,
                validityPeriod,
                status,
                balance);
    }
}

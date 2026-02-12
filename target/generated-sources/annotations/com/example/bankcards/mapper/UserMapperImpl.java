package com.example.bankcards.mapper;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.Status;
import com.example.bankcards.entity.User;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-02-12T03:19:37+0300",
    comments = "version: 1.7.0.Beta1, compiler: javac, environment: Java 21.0.8 (Eclipse Adoptium)"
)
public class UserMapperImpl implements UserMapper {

    @Override
    public UserDto toUserDto(User user) {
        if ( user == null ) {
            return null;
        }

        String email = null;
        String firstName = null;
        String lastName = null;
        Role role = null;
        List<CardDto> cards = null;

        email = user.getEmail();
        firstName = user.getFirstName();
        lastName = user.getLastName();
        role = user.getRole();
        cards = cardListToCardDtoList( user.getCards() );

        UserDto userDto = new UserDto( email, firstName, lastName, role, cards );

        return userDto;
    }

    protected CardDto cardToCardDto(Card card) {
        if ( card == null ) {
            return null;
        }

        String validityPeriod = null;
        Status status = null;
        BigDecimal balance = null;

        if ( card.getValidityPeriod() != null ) {
            validityPeriod = DateTimeFormatter.ISO_LOCAL_DATE.format( card.getValidityPeriod() );
        }
        status = card.getStatus();
        balance = card.getBalance();

        String maskCardNumber = null;
        String cardOwner = null;

        CardDto cardDto = new CardDto( maskCardNumber, cardOwner, validityPeriod, status, balance );

        return cardDto;
    }

    protected List<CardDto> cardListToCardDtoList(List<Card> list) {
        if ( list == null ) {
            return null;
        }

        List<CardDto> list1 = new ArrayList<CardDto>( list.size() );
        for ( Card card : list ) {
            list1.add( cardToCardDto( card ) );
        }

        return list1;
    }
}

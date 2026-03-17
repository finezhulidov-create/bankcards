package com.example.bankcards.util;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.Card;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class CardMapper {

    public CardDTO toDTO(Card card){
        if (card == null){
            return null;
        }
        return new CardDTO(
                card.getId(),
                card.getNumberMasked(),
                card.getHolderName(),
                formatExpyryDate(card.getExpireDate()),
                card.getCardStatus(),
                card.getBalance()

        );
    }

    public Card toEntity(CardDTO dto){
        if (dto == null){
            return null;
        }
        Card card = new Card();
        card.setId(dto.getId());
        card.setNumberMasked(dto.getNumberMasked());
        card.setHolderName(dto.getHolderName());
        card.setExpireDate(parseExpiryDate(dto.getFormattedExpiryngDate()));
        card.setCardStatus(dto.getCardStatus());
        card.setBalance(dto.getBalance());
        return card;
    }

    private LocalDate parseExpiryDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()){
            return null;
        }
        YearMonth yearMonth = YearMonth.parse(dateStr,
                DateTimeFormatter.ofPattern("MM/yy"));
        return yearMonth.atEndOfMonth();
    }

    private String formatExpyryDate(LocalDate date) {
        return date != null ? DateTimeFormatter.ofPattern("MM/yy").format(date)
                : null;
    }
}

package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Builder
@Getter
public class CardSearchCriteria {
    private String cardType;
    private CardStatus status;
    private BigDecimal minBalance;
    private BigDecimal maxBalance;

}

package com.example.bankcards.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CardBalanceDTO {
    private Long cardId;
    private String numberMasked;
    private BigDecimal balance;

}

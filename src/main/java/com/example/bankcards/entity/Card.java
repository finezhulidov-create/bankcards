package com.example.bankcards.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "card_number_encrypted", nullable = false)
    private String numberEncrypted;
    @Enumerated(EnumType.STRING)
    private CardStatus cardStatus;
    @Column(name = "card_number_masked")
    private String numberMasked;

    private String holderName;
    private BigDecimal balance;
    private LocalDate expireDate;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}

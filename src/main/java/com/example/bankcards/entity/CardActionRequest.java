package com.example.bankcards.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

@Entity
@Table(name = "card_action_request")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CardActionRequest {
    @Id
    private Long id;
    @ManyToOne
    private Card card;
    @Enumerated(EnumType.STRING)
    private CardActionType cardActionType;
    @Enumerated(EnumType.STRING)
    private RequestStatus requestStatus;

    private String userComment;
    private String adminComment;
    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

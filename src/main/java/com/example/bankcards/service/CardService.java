package com.example.bankcards.service;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface CardService {
    CardDTO createCard(CardCreateRequest createRequest);

    Page<CardDTO> getAllCards( Pageable pageable);

    CardDTO updateCardStatus(Long cardId, CardStatus status);

    CardDTO blockCard(Long cardId);

    CardDTO unblockCard(Long cardId);

    CardDTO processRequest(Long requestId, CardRequestActionProcessDTO requestDTO);

    void deleteCard(Long cardId);

    Page<CardDTO> getUserCards(Long userId, Pageable pageable);

    Page<CardDTO> getUserCards(Long userId, CardSearchCriteria criteria, Pageable pageable);

    void createRequest(Long cardId, CardRequestActionCreateDTO request );

    CardDTO getCardDetails(Long cardId);

    BigDecimal getCardBalance(Long cardId);

    List<CardBalanceDTO> getUserCardBalances(Long userId);

    void transferBetweenCards(CardTransferRequestDTO transferRequestDTO );


}

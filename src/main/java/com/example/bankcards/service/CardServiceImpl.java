package com.example.bankcards.service;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.*;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.RequestNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.CardActionRequestRepository;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.criteria.Predicate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService{
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;
    private final CardActionRequestRepository requestRepository;

    @Override
    @Transactional
    public CardDTO createCard(CardCreateRequest createRequest) {
        if (createRequest.expireDate().isBefore(LocalDate.now())){
            throw new IllegalArgumentException("Expiry date cannot be in the past");
        }
        Long userId = createRequest.userId();
        User user = userRepository.findById(userId)
                .orElseThrow(()-> new UserNotFoundException("USer with id: " + userId + " not found"));
        Card card = Card.builder()
                .numberEncrypted(createRequest.encriptedCardData())
                .numberMasked(createRequest.lastFourDigit())
                .holderName(createRequest.holderName())
                .expireDate(createRequest.expireDate())
                .cardStatus(CardStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .user(user)
                .build();
        return cardMapper.toDTO(card);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CardDTO> getAllCards(Pageable pageable) {
      return cardRepository.findAll(pageable).map(cardMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public CardDTO updateCardStatus(Long cardId, CardStatus status) {
        return switch (status){
            case BLOCKED -> blockCard(cardId);
            case ACTIVE -> unblockCard(cardId);
            default -> throw new IllegalArgumentException("Unsupported card status: " + status);
        };
    }

    @Override
    @Transactional
    public CardDTO blockCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(()-> new CardNotFoundException("Card with id: " + cardId + "not found"));
        card.setCardStatus(CardStatus.BLOCKED);
        return cardMapper.toDTO(cardRepository.save(card));
    }

    @Override
    @Transactional
    public CardDTO unblockCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(()-> new CardNotFoundException("Card with id: " + cardId + "not found"));
        if (card.getExpireDate().isBefore(LocalDate.now())){
            card.setCardStatus(CardStatus.EXPIRED);
        } else {
            card.setCardStatus(CardStatus.ACTIVE);
        }
        return cardMapper.toDTO(cardRepository.save(card));
    }

    @Override
    @Transactional
    public CardDTO processRequest(Long requestId, CardRequestActionProcessDTO requestDTO) {
        CardActionRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException("Request with id: " + requestId + "not found"));
        request.setRequestStatus(requestDTO.approved() ? RequestStatus.APPROVED : RequestStatus.REJECTED);
        request.setAdminComment(requestDTO.adminComment());

        Card card = request.getCard();
        if (requestDTO.approved()){
            if (request.getCardActionType() == CardActionType.BLOCKED){
                card.setCardStatus(CardStatus.BLOCKED);
            } else {
                if (card.getExpireDate().isBefore(LocalDate.now())){
                    card.setCardStatus(CardStatus.ACTIVE);
                } else {
                    card.setCardStatus(CardStatus.EXPIRED);
                }
            }
            card = cardRepository.save(request.getCard());
        }
        requestRepository.save(request);
        return cardMapper.toDTO(card);
    }

    @Override
    @Transactional
    public void deleteCard(Long cardId) {
        cardRepository.deleteById(cardId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CardDTO> getUserCards(Long userId, Pageable pageable) {
       if (!userRepository.existsById(userId)){
           throw new UserNotFoundException("User with this id: " + userId + "not found");
       }
       Page<Card> cardPage = cardRepository.findByUserId(userId, pageable);
       return cardPage.map(cardMapper::toDTO);
    }

    @Override
    @Transactional
    public Page<CardDTO> getUserCards(Long userId, CardSearchCriteria criteria, Pageable pageable) {
        if (!userRepository.existsById(userId)){
            throw new UserNotFoundException("User with this id: " + userId + "not found");
        }
        if (criteria.getMinBalance() != null && criteria.getMaxBalance() != null
        && criteria.getMinBalance().compareTo(criteria.getMaxBalance()) > 0){
            throw new IllegalArgumentException("Invalid balance range");
        }
        Specification<Card> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("user").get("id"), userId));
            if (criteria.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), criteria.getStatus()));
            }
            if (criteria.getMinBalance() != null) {
                predicates.add(criteriaBuilder.ge(root.get("balance"), criteria.getMinBalance()));
            }
            if (criteria.getMaxBalance() != null) {
                predicates.add(criteriaBuilder.le(root.get("balance"),criteria.getMaxBalance()));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        return cardRepository.findAll(specification, pageable).map(cardMapper::toDTO);

    }

    @Override
    public void createRequest(Long cardId, CardRequestActionCreateDTO request) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(()-> new CardNotFoundException("Card with id: "+ cardId + "not found"));

        CardActionRequest actionRequest = CardActionRequest.builder()
                .card(card)
                .cardActionType(request.action())
                .requestStatus(RequestStatus.PENDING)
                .userComment(request.userComment())
                .build();
        requestRepository.save(actionRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public CardDTO getCardDetails(Long cardId) {
       return cardMapper.toDTO(cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Card with id: "+ cardId + "not found")));

    }

    @Override
    public BigDecimal getCardBalance(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Card with id: "+ cardId + "not found"));
        return card.getBalance();
    }

    @Override
    public List<CardBalanceDTO> getUserCardBalances(Long userId) {
        List<Card> cards = cardRepository.findAllByUserId(userId);
        return cards.stream()
                .map(card -> CardBalanceDTO.builder()
                        .cardId(card.getId())
                        .numberMasked(card.getNumberMasked())
                        .balance(card.getBalance())
                        .build())
                .toList();
    }

    @Transactional
    @Override
    public void transferBetweenCards(CardTransferRequestDTO transferRequestDTO) {
        if (transferRequestDTO.getSourceCardId().equals(transferRequestDTO.getTargetCardId())){
            throw new IllegalArgumentException("Cannot transfer to the same card");
        }
        Card fromCard = cardRepository.findById(transferRequestDTO.getSourceCardId())
                .orElseThrow(() -> new CardNotFoundException("Source card not found"));
        Card toCard = cardRepository.findById(transferRequestDTO.getTargetCardId())
                .orElseThrow(()-> new CardNotFoundException("Destination card not found"));
        if (!fromCard.getCardStatus().equals(CardStatus.ACTIVE)){
            throw new IllegalStateException("Source card is not active");
        }
        if (!toCard.getCardStatus().equals(CardStatus.ACTIVE)){
            throw new IllegalStateException("Destination card is not active");
        }
        BigDecimal amount = transferRequestDTO.getAmount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (fromCard.getBalance().compareTo(amount) < 0){
            throw new IllegalStateException("Insufficient funds on source card");
        }
        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));
        cardRepository.save(fromCard);
        cardRepository.save(toCard);
    }
}

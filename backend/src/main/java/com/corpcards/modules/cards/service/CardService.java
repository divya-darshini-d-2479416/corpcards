package com.corpcards.modules.cards.service;

import com.corpcards.common.exception.BusinessException;
import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.identity.entity.User;
import com.corpcards.modules.identity.repository.UserRepository;
import com.corpcards.modules.cards.dto.CardDtos;
import com.corpcards.modules.cards.entity.*;
import com.corpcards.modules.cards.repository.*;
import com.corpcards.modules.identity.service.AuditService;
import com.corpcards.modules.notifications.service.NotificationService;
import com.corpcards.modules.notifications.entity.Notification;
import com.corpcards.modules.organizations.entity.Organization;
import com.corpcards.modules.organizations.entity.Program;
import com.corpcards.modules.organizations.repository.OrganizationRepository;
import com.corpcards.modules.organizations.repository.ProgramRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRequestRepository cardRequestRepo;
    private final CardAccountRepository cardAccountRepo;
    private final CardActivationRepository cardActivationRepo;
    private final OrganizationRepository orgRepo;
    private final ProgramRepository programRepo;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @Transactional
    public CardDtos.CardRequestResponse submitRequest(CardDtos.CardRequestCreate req, Long currentUserId) {
        Organization org = orgRepo.findById(req.getOrgId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", req.getOrgId()));
        Program program = programRepo.findById(req.getProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", req.getProgramId()));
        CardRequest request = CardRequest.builder()
                .organization(org).program(program)
                .requestedForUserId(req.getRequestedForUserId())
                .cardType(req.getCardType())
                .justification(req.getJustification())
                .requestedLimit(req.getRequestedLimit())
                .build();
        request = cardRequestRepo.save(request);
        auditService.log(currentUserId, "CARD_REQUEST_SUBMITTED", "CardRequest:" + request.getRequestId(), null);
        notificationService.send(currentUserId, "Your card request has been submitted and is pending approval.", Notification.NotificationCategory.CARD, request.getRequestId(), "CardRequest");
        // Notify all admins
        final Long savedRequestId = request.getRequestId();
        final String notifMsg = "New card request submitted by user #" + req.getRequestedForUserId() + " - Rs." + req.getRequestedLimit() + " (" + req.getCardType() + ")";
        userRepository.findByRoleAndDeletedFalse(User.UserRole.ADMIN).forEach(admin ->
                notificationService.send(admin.getUserId(), notifMsg, Notification.NotificationCategory.CARD, savedRequestId, "CardRequest")
        );
        return toRequestResponse(request);
    }

    @Transactional
    public CardDtos.CardRequestResponse reviewRequest(Long requestId, CardDtos.ReviewRequest req, Long reviewerId) {
        CardRequest request = cardRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("CardRequest", "id", requestId));
        if (request.getStatus() != CardRequest.RequestStatus.SUBMITTED) {
            throw new BusinessException("Request is not in SUBMITTED state");
        }
        request.setStatus(req.getDecision());
        request.setReviewerUserId(reviewerId);
        request.setReviewRemarks(req.getRemarks());
        request = cardRequestRepo.save(request);
        auditService.log(reviewerId, "CARD_REQUEST_REVIEWED", "CardRequest:" + requestId, req.getDecision().name());
        String cardMsg = "Your card request has been " + req.getDecision().name().toLowerCase() + ".";
        if (req.getRemarks() != null && !req.getRemarks().isBlank()) {
            cardMsg += " Remarks: " + req.getRemarks();
        }
        notificationService.send(request.getRequestedForUserId(), cardMsg,
                Notification.NotificationCategory.CARD, requestId, "CardRequest");
        return toRequestResponse(request);
    }

    @Transactional
    public CardDtos.CardAccountResponse issueCard(CardDtos.IssueCardRequest req, Long issuerId) {
        CardRequest request = cardRequestRepo.findById(req.getCardRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("CardRequest", "id", req.getCardRequestId()));
        if (request.getStatus() != CardRequest.RequestStatus.APPROVED) {
            throw new BusinessException("Card request must be APPROVED before issuance");
        }
        String cardRef = "****" + UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
        CardAccount account = CardAccount.builder()
                .organization(request.getOrganization())
                .program(request.getProgram())
                .cardRef(cardRef)
                .cardType(request.getCardType())
                .holderUserId(request.getRequestedForUserId())
                .creditLimit(req.getCreditLimit())
                .availableLimit(req.getCreditLimit())
                .status(CardAccount.CardStatus.ISSUED)
                .build();
        account = cardAccountRepo.save(account);
        request.setStatus(CardRequest.RequestStatus.ISSUED);
        cardRequestRepo.save(request);
        auditService.log(issuerId, "CARD_ISSUED", "CardAccount:" + account.getCardAccountId(), null);
        notificationService.send(request.getRequestedForUserId(),
                "Your card " + cardRef + " has been issued. Please activate it to start using.",
                Notification.NotificationCategory.CARD, account.getCardAccountId(), "CardAccount");
        return toAccountResponse(account);
    }

    @Transactional
    public CardDtos.CardAccountResponse activateCard(Long cardAccountId, CardDtos.ActivateCardRequest req, Long userId) {
        CardAccount account = cardAccountRepo.findById(cardAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("CardAccount", "id", cardAccountId));
        if (account.getStatus() != CardAccount.CardStatus.ISSUED) {
            throw new BusinessException("Card must be in ISSUED state to activate");
        }
        account.setStatus(CardAccount.CardStatus.ACTIVE);
        CardActivation activation = CardActivation.builder()
                .cardAccount(account).activationMethod(req.getMethod()).build();
        cardActivationRepo.save(activation);
        account = cardAccountRepo.save(account);
        auditService.log(userId, "CARD_ACTIVATED", "CardAccount:" + cardAccountId, null);
        notificationService.send(userId, "Card " + account.getCardRef() + " is now active.",
                Notification.NotificationCategory.CARD, cardAccountId, "CardAccount");
        return toAccountResponse(account);
    }

    @Transactional
    public CardDtos.CardAccountResponse updateCardStatus(Long cardAccountId, CardDtos.UpdateCardStatusRequest req, Long userId) {
        CardAccount account = cardAccountRepo.findById(cardAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("CardAccount", "id", cardAccountId));
        account.setStatus(req.getStatus());
        if (req.getStatus() == CardAccount.CardStatus.CLOSED) {
            account.setCloseDate(LocalDate.now());
        }
        account = cardAccountRepo.save(account);
        auditService.log(userId, "CARD_STATUS_UPDATED", "CardAccount:" + cardAccountId, req.getStatus().name());
        return toAccountResponse(account);
    }

    @Transactional
    public CardDtos.CardAccountResponse updateLimit(Long cardAccountId, CardDtos.UpdateLimitRequest req, Long userId) {
        CardAccount account = cardAccountRepo.findById(cardAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("CardAccount", "id", cardAccountId));
        account.setCreditLimit(req.getNewLimit());
        account.setAvailableLimit(req.getNewLimit());
        account = cardAccountRepo.save(account);
        auditService.log(userId, "CARD_LIMIT_UPDATED", "CardAccount:" + cardAccountId, req.getNewLimit().toString());
        return toAccountResponse(account);
    }

    @Transactional(readOnly = true)
    public Page<CardDtos.CardRequestResponse> getRequestsByUser(Long userId, Pageable pageable) {
        return cardRequestRepo.findByRequestedForUserIdAndDeletedFalse(userId, pageable).map(this::toRequestResponse);
    }

    @Transactional(readOnly = true)
    public Page<CardDtos.CardRequestResponse> getAllRequests(Pageable pageable) {
        return cardRequestRepo.findByDeletedFalse(pageable).map(this::toRequestResponse);
    }

    @Transactional(readOnly = true)
    public Page<CardDtos.CardRequestResponse> getRequestsByStatus(CardRequest.RequestStatus status, Pageable pageable) {
        return cardRequestRepo.findByStatusAndDeletedFalse(status, pageable).map(this::toRequestResponse);
    }

    @Transactional(readOnly = true)
    public Page<CardDtos.CardAccountResponse> getAccountsByUser(Long userId, Pageable pageable) {
        return cardAccountRepo.findByHolderUserIdAndDeletedFalse(userId, pageable).map(this::toAccountResponse);
    }

    @Transactional(readOnly = true)
    public Page<CardDtos.CardAccountResponse> getAccountsByProgram(Long programId, Pageable pageable) {
        return cardAccountRepo.findByProgram_ProgramIdAndDeletedFalse(programId, pageable).map(this::toAccountResponse);
    }

    @Transactional(readOnly = true)
    public CardDtos.CardAccountResponse getAccountById(Long id) {
        return toAccountResponse(cardAccountRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CardAccount", "id", id)));
    }

    private CardDtos.CardRequestResponse toRequestResponse(CardRequest r) {
        CardDtos.CardRequestResponse d = new CardDtos.CardRequestResponse();
        d.setRequestId(r.getRequestId());
        d.setOrgId(r.getOrganization().getOrgId());
        d.setProgramId(r.getProgram().getProgramId());
        d.setRequestedForUserId(r.getRequestedForUserId());
        d.setCardType(r.getCardType().name());
        d.setJustification(r.getJustification());
        d.setRequestedLimit(r.getRequestedLimit());
        d.setRequestedDate(r.getRequestedDate() != null ? r.getRequestedDate().toString() : null);
        d.setStatus(r.getStatus().name());
        d.setReviewRemarks(r.getReviewRemarks());
        d.setCreatedAt(r.getCreatedAt() != null ? r.getCreatedAt().toString() : null);
        return d;
    }

    private CardDtos.CardAccountResponse toAccountResponse(CardAccount a) {
        CardDtos.CardAccountResponse d = new CardDtos.CardAccountResponse();
        d.setCardAccountId(a.getCardAccountId());
        d.setOrgId(a.getOrganization().getOrgId());
        d.setProgramId(a.getProgram().getProgramId());
        d.setCardRef(a.getCardRef());
        d.setCardType(a.getCardType().name());
        d.setHolderUserId(a.getHolderUserId());
        d.setCreditLimit(a.getCreditLimit());
        d.setAvailableLimit(a.getAvailableLimit());
        d.setStatus(a.getStatus().name());
        d.setOpenDate(a.getOpenDate() != null ? a.getOpenDate().toString() : null);
        d.setCloseDate(a.getCloseDate() != null ? a.getCloseDate().toString() : null);
        d.setCreatedAt(a.getCreatedAt() != null ? a.getCreatedAt().toString() : null);
        return d;
    }
}
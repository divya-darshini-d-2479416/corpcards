package com.corpcards.modules.cards;

import com.corpcards.common.exception.BusinessException;
import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.cards.dto.CardDtos;
import com.corpcards.modules.cards.entity.*;
import com.corpcards.modules.cards.repository.*;
import com.corpcards.modules.cards.service.CardService;
import com.corpcards.modules.identity.service.AuditService;
import com.corpcards.modules.notifications.service.NotificationService;
import com.corpcards.modules.organizations.entity.Organization;
import com.corpcards.modules.organizations.entity.Program;
import com.corpcards.modules.organizations.repository.OrganizationRepository;
import com.corpcards.modules.organizations.repository.ProgramRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CardService Unit Tests")
class CardServiceTest {

    @Mock private CardRequestRepository cardRequestRepo;
    @Mock private CardAccountRepository cardAccountRepo;
    @Mock private CardActivationRepository cardActivationRepo;
    @Mock private OrganizationRepository orgRepo;
    @Mock private ProgramRepository programRepo;
    @Mock private AuditService auditService;
    @Mock private NotificationService notificationService;

    @InjectMocks private CardService cardService;

    private Organization org;
    private Program program;
    private CardAccount activeAccount;
    private CardRequest approvedRequest;

    @BeforeEach
    void setUp() {
        org = Organization.builder().orgId(1L).legalName("ACME Corp").build();
        program = Program.builder().programId(1L).organization(org)
                .programName("Travel Cards").productType(Program.ProductType.TE).build();

        activeAccount = CardAccount.builder()
                .cardAccountId(10L).organization(org).program(program)
                .cardRef("****1234").cardType(CardRequest.CardType.PLASTIC)
                .holderUserId(5L).creditLimit(new BigDecimal("5000"))
                .availableLimit(new BigDecimal("4500")).status(CardAccount.CardStatus.ISSUED)
                .build();

        approvedRequest = CardRequest.builder()
                .requestId(20L).organization(org).program(program)
                .requestedForUserId(5L).cardType(CardRequest.CardType.PLASTIC)
                .requestedLimit(new BigDecimal("5000")).status(CardRequest.RequestStatus.APPROVED)
                .build();
    }

    // ── Submit Request ────────────────────────────────────────────────────────
    @Nested
    @DisplayName("submitRequest()")
    class SubmitRequest {

        @Test
        @DisplayName("should create a card request with SUBMITTED status")
        void submit_success() {
            CardDtos.CardRequestCreate req = new CardDtos.CardRequestCreate();
            req.setOrgId(1L); req.setProgramId(1L); req.setRequestedForUserId(5L);
            req.setCardType(CardRequest.CardType.PLASTIC); req.setRequestedLimit(new BigDecimal("5000"));

            when(orgRepo.findById(1L)).thenReturn(Optional.of(org));
            when(programRepo.findById(1L)).thenReturn(Optional.of(program));
            CardRequest saved = CardRequest.builder().requestId(20L).organization(org).program(program)
                    .requestedForUserId(5L).cardType(CardRequest.CardType.PLASTIC)
                    .requestedLimit(new BigDecimal("5000")).status(CardRequest.RequestStatus.SUBMITTED).build();
            when(cardRequestRepo.save(any())).thenReturn(saved);

            CardDtos.CardRequestResponse result = cardService.submitRequest(req, 5L);

            assertThat(result.getStatus()).isEqualTo("SUBMITTED");
            assertThat(result.getRequestId()).isEqualTo(20L);
            verify(cardRequestRepo).save(any());
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when org not found")
        void submit_orgNotFound_throws() {
            CardDtos.CardRequestCreate req = new CardDtos.CardRequestCreate();
            req.setOrgId(999L); req.setProgramId(1L); req.setRequestedForUserId(5L);
            req.setCardType(CardRequest.CardType.PLASTIC);

            when(orgRepo.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> cardService.submitRequest(req, 5L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // ── Review Request ────────────────────────────────────────────────────────
    @Nested
    @DisplayName("reviewRequest()")
    class ReviewRequest {

        @Test
        @DisplayName("should approve a SUBMITTED request")
        void review_approve_success() {
            CardRequest submitted = CardRequest.builder()
                    .requestId(20L).organization(org).program(program)
                    .requestedForUserId(5L).status(CardRequest.RequestStatus.SUBMITTED).build();

            CardDtos.ReviewRequest req = new CardDtos.ReviewRequest();
            req.setDecision(CardRequest.RequestStatus.APPROVED);
            req.setRemarks("Approved by manager");

            when(cardRequestRepo.findById(20L)).thenReturn(Optional.of(submitted));
            when(cardRequestRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            CardDtos.CardRequestResponse result = cardService.reviewRequest(20L, req, 2L);
            assertThat(result.getStatus()).isEqualTo("APPROVED");
        }

        @Test
        @DisplayName("should throw BusinessException when request is not SUBMITTED")
        void review_notSubmitted_throws() {
            CardRequest issued = CardRequest.builder()
                    .requestId(20L).organization(org).program(program)
                    .requestedForUserId(5L).status(CardRequest.RequestStatus.ISSUED).build();

            CardDtos.ReviewRequest req = new CardDtos.ReviewRequest();
            req.setDecision(CardRequest.RequestStatus.APPROVED);

            when(cardRequestRepo.findById(20L)).thenReturn(Optional.of(issued));

            assertThatThrownBy(() -> cardService.reviewRequest(20L, req, 2L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("SUBMITTED");
        }
    }

    // ── Issue Card ────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("issueCard()")
    class IssueCard {

        @Test
        @DisplayName("should issue card for APPROVED request")
        void issue_success() {
            CardDtos.IssueCardRequest req = new CardDtos.IssueCardRequest();
            req.setCardRequestId(20L); req.setCreditLimit(new BigDecimal("5000"));

            when(cardRequestRepo.findById(20L)).thenReturn(Optional.of(approvedRequest));
            when(cardAccountRepo.save(any())).thenAnswer(inv -> {
                CardAccount a = inv.getArgument(0);
                a.setCardAccountId(10L); return a;
            });
            when(cardRequestRepo.save(any())).thenReturn(approvedRequest);

            CardDtos.CardAccountResponse result = cardService.issueCard(req, 3L);
            assertThat(result.getStatus()).isEqualTo("ISSUED");
            assertThat(result.getCreditLimit()).isEqualByComparingTo("5000");
        }

        @Test
        @DisplayName("should throw BusinessException when request is not APPROVED")
        void issue_notApproved_throws() {
            approvedRequest.setStatus(CardRequest.RequestStatus.SUBMITTED);
            CardDtos.IssueCardRequest req = new CardDtos.IssueCardRequest();
            req.setCardRequestId(20L); req.setCreditLimit(new BigDecimal("1000"));

            when(cardRequestRepo.findById(20L)).thenReturn(Optional.of(approvedRequest));
            assertThatThrownBy(() -> cardService.issueCard(req, 3L))
                    .isInstanceOf(BusinessException.class);
        }
    }

    // ── Activate Card ─────────────────────────────────────────────────────────
    @Nested
    @DisplayName("activateCard()")
    class ActivateCard {

        @Test
        @DisplayName("should activate a card in ISSUED state")
        void activate_success() {
            CardDtos.ActivateCardRequest req = new CardDtos.ActivateCardRequest();
            req.setMethod(CardActivation.ActivationMethod.PORTAL);

            when(cardAccountRepo.findById(10L)).thenReturn(Optional.of(activeAccount));
            when(cardAccountRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(cardActivationRepo.save(any())).thenReturn(new CardActivation());

            CardDtos.CardAccountResponse result = cardService.activateCard(10L, req, 5L);
            assertThat(result.getStatus()).isEqualTo("ACTIVE");
        }

        @Test
        @DisplayName("should throw BusinessException when card is already ACTIVE")
        void activate_alreadyActive_throws() {
            activeAccount.setStatus(CardAccount.CardStatus.ACTIVE);
            CardDtos.ActivateCardRequest req = new CardDtos.ActivateCardRequest();
            req.setMethod(CardActivation.ActivationMethod.PORTAL);

            when(cardAccountRepo.findById(10L)).thenReturn(Optional.of(activeAccount));
            assertThatThrownBy(() -> cardService.activateCard(10L, req, 5L))
                    .isInstanceOf(BusinessException.class);
        }
    }

    // ── Update Limit ──────────────────────────────────────────────────────────
    @Nested
    @DisplayName("updateLimit()")
    class UpdateLimit {

        @Test
        @DisplayName("should update credit and available limit")
        void updateLimit_success() {
            activeAccount.setStatus(CardAccount.CardStatus.ACTIVE);
            CardDtos.UpdateLimitRequest req = new CardDtos.UpdateLimitRequest();
            req.setNewLimit(new BigDecimal("10000"));

            when(cardAccountRepo.findById(10L)).thenReturn(Optional.of(activeAccount));
            when(cardAccountRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            CardDtos.CardAccountResponse result = cardService.updateLimit(10L, req, 3L);
            assertThat(result.getCreditLimit()).isEqualByComparingTo("10000");
            assertThat(result.getAvailableLimit()).isEqualByComparingTo("10000");
        }
    }
}

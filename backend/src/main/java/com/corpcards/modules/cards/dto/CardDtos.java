package com.corpcards.modules.cards.dto;

import com.corpcards.modules.cards.entity.CardAccount;
import com.corpcards.modules.cards.entity.CardActivation;
import com.corpcards.modules.cards.entity.CardRequest;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

public class CardDtos {

    @Data
    public static class CardRequestCreate {
        @NotNull private Long orgId;
        @NotNull private Long programId;
        @NotNull private Long requestedForUserId;
        @NotNull private CardRequest.CardType cardType;
        private String justification;
        @DecimalMin("0.01") private BigDecimal requestedLimit;
    }

    @Data
    public static class CardRequestResponse {
        private Long requestId;
        private Long orgId;
        private Long programId;
        private Long requestedForUserId;
        private String cardType;
        private String justification;
        private BigDecimal requestedLimit;
        private String requestedDate;
        private String status;
        private String reviewRemarks;
        private String createdAt;
    }

    @Data
    public static class ReviewRequest {
        @NotNull private CardRequest.RequestStatus decision;
        private String remarks;
    }

    @Data
    public static class IssueCardRequest {
        @NotNull private Long cardRequestId;
        @NotNull private BigDecimal creditLimit;
    }

    @Data
    public static class CardAccountResponse {
        private Long cardAccountId;
        private Long orgId;
        private Long programId;
        private String cardRef;
        private String cardType;
        private Long holderUserId;
        private BigDecimal creditLimit;
        private BigDecimal availableLimit;
        private String status;
        private String openDate;
        private String closeDate;
        private String createdAt;
    }

    @Data
    public static class ActivateCardRequest {
        @NotNull private CardActivation.ActivationMethod method;
    }

    @Data
    public static class UpdateCardStatusRequest {
        @NotNull private CardAccount.CardStatus status;
        private String reason;
    }

    @Data
    public static class UpdateLimitRequest {
        @NotNull @DecimalMin("0.01") private BigDecimal newLimit;
    }
}

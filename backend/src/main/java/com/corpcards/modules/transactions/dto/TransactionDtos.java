package com.corpcards.modules.transactions.dto;

import com.corpcards.modules.transactions.entity.CardTransaction;
import com.corpcards.modules.transactions.entity.Receipt;
import com.corpcards.modules.transactions.entity.TxnFeed;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionDtos {

    @Data
    public static class SimulateTransactionRequest {
        @NotNull private Long cardAccountId;
        @NotNull private LocalDate txnDate;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        private String currency = "USD";
        @NotBlank private String merchantName;
        private String merchantCountry;
        private String mcc;
        private String authCode;
    }

    @Data
    public static class TransactionResponse {
        private Long txnId;
        private Long cardAccountId;
        private String txnDate;
        private String postDate;
        private BigDecimal amount;
        private String currency;
        private String merchantName;
        private String merchantCountry;
        private String mcc;
        private String authCode;
        private String status;
        private String createdAt;
        private boolean receiptAttached;
        private Long receiptId;
    }

    @Data
    public static class CreateFeedRequest {
        @NotNull private Long programId;
        @NotBlank private String source;
        private Integer rowCount;
    }

    @Data
    public static class FeedResponse {
        private Long feedId;
        private Long programId;
        private String source;
        private String receivedDate;
        private Integer rowCount;
        private String status;
    }

    @Data
    public static class AttachReceiptRequest {
        @NotNull private Long txnId;
        @NotBlank private String fileUri;
    }

    @Data
    public static class ReceiptResponse {
        private Long receiptId;
        private Long txnId;
        private String fileUri;
        private Long uploadedBy;
        private String uploadedDate;
        private String status;
    }
}
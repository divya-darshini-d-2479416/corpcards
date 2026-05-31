package com.corpcards.modules.disputes.dto;

import com.corpcards.modules.disputes.entity.DisputeCase;
import com.corpcards.modules.disputes.entity.DisputeDocument;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class DisputeDtos {

    @Data
    public static class OpenDisputeRequest {
        @NotNull private Long txnId;
        @NotBlank private String reasonCode;
        @NotBlank private String description;
    }

    @Data
    public static class DisputeCaseResponse {
        private Long caseId;
        private Long txnId;
        private String reasonCode;
        private String description;
        private String openedDate;
        private String status;
        private String createdAt;
    }

    @Data
    public static class UpdateDisputeStatusRequest {
        @NotNull private DisputeCase.DisputeStatus status;
    }

    @Data
    public static class AddDocumentRequest {
        @NotNull private DisputeDocument.DocType docType;
        @NotBlank private String fileUri;
    }

    @Data
    public static class DisputeDocumentResponse {
        private Long disputeDocId;
        private Long caseId;
        private String docType;
        private String fileUri;
        private String uploadedDate;
    }
}

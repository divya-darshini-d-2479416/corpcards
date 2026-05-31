package com.corpcards.modules.expenses.dto;

import com.corpcards.modules.expenses.entity.ApprovalStep;
import com.corpcards.modules.expenses.entity.ExpenseLine;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ExpenseDtos {

    @Data
    public static class CreateExpenseLineRequest {
        private Long txnId;
        @NotNull private LocalDate expenseDate;
        @NotNull private ExpenseLine.ExpenseCategory category;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        private String currency = "USD";
        private BigDecimal taxAmount;
        private String costCenterCode;
        private String notes;
    }

    @Data
    public static class ExpenseLineResponse {
        private Long expenseLineId;
        private Long txnId;
        private Long userId;
        private String expenseDate;
        private String category;
        private BigDecimal amount;
        private String currency;
        private BigDecimal taxAmount;
        private String costCenterCode;
        private String notes;
        private String status;
    }

    @Data
    public static class CreateReportRequest {
        @NotNull private LocalDate periodStart;
        @NotNull private LocalDate periodEnd;
        private List<Long> expenseLineIds;
    }

    @Data
    public static class ReportResponse {
        private Long reportId;
        private Long userId;
        private String periodStart;
        private String periodEnd;
        private BigDecimal totalAmount;
        private String submittedDate;
        private String status;
        private List<ExpenseLineResponse> lines;
        private List<ApprovalStepResponse> approvalSteps;
        private String createdAt;
    }

    @Data
    public static class ApprovalStepResponse {
        private Long stepId;
        private Long approverUserId;
        private String decision;
        private String decisionDate;
        private String remarks;
        private Integer stepOrder;
    }

    @Data
    public static class ApproveRejectRequest {
        @NotNull private ApprovalStep.Decision decision;
        private String remarks;
    }

    @Data
    public static class PolicyCheckResponse {
        private Long policyCheckId;
        private String ruleName;
        private String result;
        private String details;
        private String checkedDate;
    }
}

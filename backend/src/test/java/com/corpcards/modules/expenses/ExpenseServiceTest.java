package com.corpcards.modules.expenses;

import com.corpcards.common.exception.BusinessException;
import com.corpcards.modules.expenses.dto.ExpenseDtos;
import com.corpcards.modules.expenses.entity.*;
import com.corpcards.modules.expenses.repository.*;
import com.corpcards.modules.expenses.service.ExpenseService;
import com.corpcards.modules.identity.service.AuditService;
import com.corpcards.modules.notifications.service.NotificationService;
import com.corpcards.modules.transactions.repository.CardTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ExpenseService Unit Tests")
class ExpenseServiceTest {

    @Mock private ExpenseLineRepository lineRepo;
    @Mock private ExpenseReportRepository reportRepo;
    @Mock private ApprovalStepRepository approvalRepo;
    @Mock private PolicyCheckRepository policyCheckRepo;
    @Mock private CardTransactionRepository txnRepo;
    @Mock private AuditService auditService;
    @Mock private NotificationService notificationService;

    @InjectMocks private ExpenseService expenseService;

    private ExpenseReport draftReport;
    private ExpenseReport submittedReport;

    @BeforeEach
    void setUp() {
        draftReport = ExpenseReport.builder()
                .reportId(1L).userId(5L)
                .periodStart(LocalDate.of(2024, 1, 1))
                .periodEnd(LocalDate.of(2024, 1, 31))
                .totalAmount(BigDecimal.ZERO)
                .status(ExpenseReport.ReportStatus.DRAFT)
                .build();

        submittedReport = ExpenseReport.builder()
                .reportId(2L).userId(5L)
                .periodStart(LocalDate.of(2024, 1, 1))
                .periodEnd(LocalDate.of(2024, 1, 31))
                .totalAmount(new BigDecimal("250.00"))
                .status(ExpenseReport.ReportStatus.SUBMITTED)
                .build();
    }

    // ── Create Expense Line ───────────────────────────────────────────────────
    @Nested
    @DisplayName("createLine()")
    class CreateLine {

        @Test
        @DisplayName("should create an out-of-pocket expense line without txnId")
        void createOOP_success() {
            ExpenseDtos.CreateExpenseLineRequest req = new ExpenseDtos.CreateExpenseLineRequest();
            req.setExpenseDate(LocalDate.now()); req.setCategory(ExpenseLine.ExpenseCategory.MEAL);
            req.setAmount(new BigDecimal("45.00")); req.setCurrency("USD");

            ExpenseLine saved = ExpenseLine.builder().expenseLineId(1L).userId(5L)
                    .expenseDate(LocalDate.now()).category(ExpenseLine.ExpenseCategory.MEAL)
                    .amount(new BigDecimal("45.00")).currency("USD").status(ExpenseLine.LineStatus.DRAFT).build();

            when(lineRepo.save(any())).thenReturn(saved);

            ExpenseDtos.ExpenseLineResponse result = expenseService.createLine(req, 5L);
            assertThat(result.getAmount()).isEqualByComparingTo("45.00");
            assertThat(result.getCategory()).isEqualTo("MEAL");
        }
    }

    // ── Create Report ─────────────────────────────────────────────────────────
    @Nested
    @DisplayName("createReport()")
    class CreateReport {

        @Test
        @DisplayName("should create a report with DRAFT status")
        void create_success() {
            ExpenseDtos.CreateReportRequest req = new ExpenseDtos.CreateReportRequest();
            req.setPeriodStart(LocalDate.of(2024, 1, 1)); req.setPeriodEnd(LocalDate.of(2024, 1, 31));
            req.setExpenseLineIds(Collections.emptyList());

            when(reportRepo.save(any())).thenReturn(draftReport);
            when(lineRepo.findByExpenseReport_ReportIdAndDeletedFalse(any())).thenReturn(Collections.emptyList());
            when(approvalRepo.findByExpenseReport_ReportIdOrderByStepOrder(any())).thenReturn(Collections.emptyList());

            ExpenseDtos.ReportResponse result = expenseService.createReport(req, 5L);
            assertThat(result.getStatus()).isEqualTo("DRAFT");
            assertThat(result.getUserId()).isEqualTo(5L);
        }
    }

    // ── Submit Report ─────────────────────────────────────────────────────────
    @Nested
    @DisplayName("submitReport()")
    class SubmitReport {

        @Test
        @DisplayName("should transition report to SUBMITTED with policy checks")
        void submit_success() {
            when(reportRepo.findById(1L)).thenReturn(Optional.of(draftReport));
            when(lineRepo.findByExpenseReport_ReportIdAndDeletedFalse(1L)).thenReturn(Collections.emptyList());
            when(reportRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(approvalRepo.save(any())).thenReturn(new ApprovalStep());
            when(policyCheckRepo.save(any())).thenReturn(new PolicyCheck());
            when(approvalRepo.findByExpenseReport_ReportIdOrderByStepOrder(any())).thenReturn(Collections.emptyList());

            ExpenseDtos.ReportResponse result = expenseService.submitReport(1L, 5L);
            assertThat(result.getStatus()).isEqualTo("SUBMITTED");
        }

        @Test
        @DisplayName("should throw BusinessException when report is not in DRAFT state")
        void submit_notDraft_throws() {
            when(reportRepo.findById(2L)).thenReturn(Optional.of(submittedReport));
            assertThatThrownBy(() -> expenseService.submitReport(2L, 5L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("DRAFT");
        }

        @Test
        @DisplayName("should throw BusinessException when user is not the owner")
        void submit_wrongUser_throws() {
            when(reportRepo.findById(1L)).thenReturn(Optional.of(draftReport));
            assertThatThrownBy(() -> expenseService.submitReport(1L, 99L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("authorized");
        }
    }

    // ── Approve / Reject ──────────────────────────────────────────────────────
    @Nested
    @DisplayName("approveOrReject()")
    class ApproveReject {

        @Test
        @DisplayName("should approve report and set status to APPROVED")
        void approve_success() {
            ApprovalStep pending = ApprovalStep.builder()
                    .stepId(1L).expenseReport(submittedReport)
                    .approverUserId(2L).decision(ApprovalStep.Decision.PENDING).stepOrder(1).build();

            ExpenseDtos.ApproveRejectRequest req = new ExpenseDtos.ApproveRejectRequest();
            req.setDecision(ApprovalStep.Decision.APPROVED); req.setRemarks("Looks good");

            when(reportRepo.findById(2L)).thenReturn(Optional.of(submittedReport));
            when(approvalRepo.findTopByExpenseReport_ReportIdAndDecisionOrderByStepOrder(2L, ApprovalStep.Decision.PENDING))
                    .thenReturn(Optional.of(pending));
            when(approvalRepo.save(any())).thenReturn(pending);
            when(reportRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(lineRepo.findByExpenseReport_ReportIdAndDeletedFalse(any())).thenReturn(Collections.emptyList());
            when(approvalRepo.findByExpenseReport_ReportIdOrderByStepOrder(any())).thenReturn(Collections.emptyList());

            ExpenseDtos.ReportResponse result = expenseService.approveOrReject(2L, req, 2L);
            assertThat(result.getStatus()).isEqualTo("APPROVED");
        }

        @Test
        @DisplayName("should reject report and set status to REJECTED")
        void reject_success() {
            ApprovalStep pending = ApprovalStep.builder()
                    .stepId(1L).expenseReport(submittedReport)
                    .approverUserId(2L).decision(ApprovalStep.Decision.PENDING).stepOrder(1).build();

            ExpenseDtos.ApproveRejectRequest req = new ExpenseDtos.ApproveRejectRequest();
            req.setDecision(ApprovalStep.Decision.REJECTED); req.setRemarks("Missing receipts");

            when(reportRepo.findById(2L)).thenReturn(Optional.of(submittedReport));
            when(approvalRepo.findTopByExpenseReport_ReportIdAndDecisionOrderByStepOrder(2L, ApprovalStep.Decision.PENDING))
                    .thenReturn(Optional.of(pending));
            when(approvalRepo.save(any())).thenReturn(pending);
            when(reportRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(lineRepo.findByExpenseReport_ReportIdAndDeletedFalse(any())).thenReturn(Collections.emptyList());
            when(approvalRepo.findByExpenseReport_ReportIdOrderByStepOrder(any())).thenReturn(Collections.emptyList());

            ExpenseDtos.ReportResponse result = expenseService.approveOrReject(2L, req, 2L);
            assertThat(result.getStatus()).isEqualTo("REJECTED");
        }

        @Test
        @DisplayName("should throw BusinessException when no pending approval step")
        void approve_noPendingStep_throws() {
            ExpenseDtos.ApproveRejectRequest req = new ExpenseDtos.ApproveRejectRequest();
            req.setDecision(ApprovalStep.Decision.APPROVED);

            when(reportRepo.findById(2L)).thenReturn(Optional.of(submittedReport));
            when(approvalRepo.findTopByExpenseReport_ReportIdAndDecisionOrderByStepOrder(2L, ApprovalStep.Decision.PENDING))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> expenseService.approveOrReject(2L, req, 2L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("pending");
        }
    }
}

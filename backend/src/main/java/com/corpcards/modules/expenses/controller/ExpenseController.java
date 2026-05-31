package com.corpcards.modules.expenses.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.common.response.PagedResponse;
import com.corpcards.modules.expenses.dto.ExpenseDtos;
import com.corpcards.modules.expenses.service.ExpenseService;
import com.corpcards.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/expenses")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "06. Expenses, Reports & Approvals", description = "Expense lines, reports, multi-level approvals")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/lines")
    @Operation(summary = "Create an expense line")
    public ResponseEntity<ApiResponse<ExpenseDtos.ExpenseLineResponse>> createLine(
            @Valid @RequestBody ExpenseDtos.CreateExpenseLineRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Expense line created", expenseService.createLine(req, user.getUserId())));
    }

    @GetMapping("/lines/my")
    @Operation(summary = "Get my expense lines")
    public ResponseEntity<ApiResponse<java.util.List<ExpenseDtos.ExpenseLineResponse>>> getMyLines(
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(expenseService.getLinesByUser(user.getUserId())));
    }

    @PostMapping("/reports")
    @Operation(summary = "Create an expense report")
    public ResponseEntity<ApiResponse<ExpenseDtos.ReportResponse>> createReport(
            @Valid @RequestBody ExpenseDtos.CreateReportRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Report created", expenseService.createReport(req, user.getUserId())));
    }

    @PostMapping("/reports/{id}/submit")
    @Operation(summary = "Submit a report for approval")
    public ResponseEntity<ApiResponse<ExpenseDtos.ReportResponse>> submit(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Report submitted", expenseService.submitReport(id, user.getUserId())));
    }

    @PostMapping("/reports/{id}/decision")
    @PreAuthorize("hasAnyRole('MANAGER','CORP_ADMIN','ADMIN')")
    @Operation(summary = "Approve or reject a report")
    public ResponseEntity<ApiResponse<ExpenseDtos.ReportResponse>> decide(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseDtos.ApproveRejectRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Decision recorded", expenseService.approveOrReject(id, req, user.getUserId())));
    }

    @GetMapping("/reports/my")
    @Operation(summary = "Get my expense reports")
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseDtos.ReportResponse>>> myReports(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(expenseService.getMyReports(user.getUserId(), PageRequest.of(page, size, Sort.by("createdAt").descending())))));
    }

    @GetMapping("/reports/all")
    @PreAuthorize("hasAnyRole('ADMIN','CORP_ADMIN','FINANCE')")
    @Operation(summary = "Get all expense reports (Admin)")
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseDtos.ReportResponse>>> allReports(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(expenseService.getAllReports(PageRequest.of(page, size, Sort.by("createdAt").descending())))));
    }

    @GetMapping("/reports/pending-approvals")
    @PreAuthorize("hasAnyRole('MANAGER','CORP_ADMIN','ADMIN','FINANCE')")
    @Operation(summary = "Get reports pending my approval")
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseDtos.ReportResponse>>> pendingApprovals(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(expenseService.getPendingApprovals(user.getUserId(), PageRequest.of(page, size)))));
    }

    @GetMapping("/reports/{id}")
    @Operation(summary = "Get expense report by ID")
    public ResponseEntity<ApiResponse<ExpenseDtos.ReportResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(expenseService.getReportById(id)));
    }

    @GetMapping("/reports/{id}/policy-checks")
    @Operation(summary = "Get policy check results for a report")
    public ResponseEntity<ApiResponse<List<ExpenseDtos.PolicyCheckResponse>>> policyChecks(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(expenseService.getPolicyChecks(id)));
    }
}
package com.corpcards.modules.transactions.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.common.response.PagedResponse;
import com.corpcards.modules.transactions.dto.TransactionDtos;
import com.corpcards.modules.transactions.service.TransactionService;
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
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "05. Transactions, Feeds & Receipts", description = "Simulate transactions, feeds, and receipt attachment")
public class TransactionController {

    private final TransactionService txnService;

    @PostMapping("/simulate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Simulate a transaction (Phase-1 reference)")
    public ResponseEntity<ApiResponse<TransactionDtos.TransactionResponse>> simulate(
            @Valid @RequestBody TransactionDtos.SimulateTransactionRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Transaction simulated", txnService.simulate(req, user.getUserId())));
    }

    @GetMapping("/card/{cardAccountId}")
    @Operation(summary = "Get transactions for a card")
    public ResponseEntity<ApiResponse<PagedResponse<TransactionDtos.TransactionResponse>>> byCard(
            @PathVariable Long cardAccountId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(txnService.getByCard(cardAccountId, PageRequest.of(page, size, Sort.by("txnDate").descending())))));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','ISSUER_OPS','FINANCE','CORP_ADMIN','MANAGER')")
    @Operation(summary = "Get all transactions (Admin/Finance/IssuerOps/Manager)")
    public ResponseEntity<ApiResponse<PagedResponse<TransactionDtos.TransactionResponse>>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(txnService.getAll(PageRequest.of(page, size, Sort.by("txnDate").descending())))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID")
    public ResponseEntity<ApiResponse<TransactionDtos.TransactionResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(txnService.getById(id)));
    }

    @PostMapping("/feeds")
    @PreAuthorize("hasAnyRole('ISSUER_OPS','ADMIN')")
    @Operation(summary = "Create transaction feed reference")
    public ResponseEntity<ApiResponse<TransactionDtos.FeedResponse>> createFeed(
            @Valid @RequestBody TransactionDtos.CreateFeedRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Feed created", txnService.createFeed(req)));
    }

    @PostMapping("/receipts")
    @Operation(summary = "Attach a receipt to a transaction")
    public ResponseEntity<ApiResponse<TransactionDtos.ReceiptResponse>> attachReceipt(
            @Valid @RequestBody TransactionDtos.AttachReceiptRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Receipt attached", txnService.attachReceipt(req, user.getUserId())));
    }

    @PostMapping(value = "/receipts/upload", consumes = "multipart/form-data")
    @Operation(summary = "Upload a receipt file for a transaction")
    public ResponseEntity<ApiResponse<TransactionDtos.ReceiptResponse>> uploadReceipt(
            @RequestParam("txnId") Long txnId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Receipt uploaded", txnService.uploadReceipt(txnId, file, user.getUserId())));
    }

    @GetMapping("/receipts/{receiptId}/file")
    @Operation(summary = "Download a receipt file")
    public ResponseEntity<org.springframework.core.io.Resource> downloadReceipt(@PathVariable Long receiptId) {
        var rf = txnService.loadReceiptFile(receiptId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "inline; filename=\"" + rf.filename() + "\"")
                .contentType(org.springframework.http.MediaType.parseMediaType(rf.contentType()))
                .body(rf.resource());
    }
}
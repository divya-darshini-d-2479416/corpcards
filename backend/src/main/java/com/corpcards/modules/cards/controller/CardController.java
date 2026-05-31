package com.corpcards.modules.cards.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.common.response.PagedResponse;
import com.corpcards.modules.cards.dto.CardDtos;
import com.corpcards.modules.cards.entity.CardRequest;
import com.corpcards.modules.cards.service.CardService;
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

@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "03. Cards — Requests, Issuance & Lifecycle", description = "Card request, review, issuance, activation, status")
public class CardController {

    private final CardService cardService;

    @PostMapping("/requests")
    @Operation(summary = "Submit a card request")
    public ResponseEntity<ApiResponse<CardDtos.CardRequestResponse>> submitRequest(
            @Valid @RequestBody CardDtos.CardRequestCreate req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Card request submitted", cardService.submitRequest(req, user.getUserId())));
    }

    @GetMapping("/requests/all")
    @PreAuthorize("hasAnyRole('ADMIN','CORP_ADMIN','ISSUER_OPS')")
    @Operation(summary = "Get all card requests (Admin); filter by status with ?status=SUBMITTED|APPROVED|REJECTED|ISSUED")
    public ResponseEntity<ApiResponse<PagedResponse<CardDtos.CardRequestResponse>>> allRequests(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var result = (status != null && !status.isBlank())
                ? cardService.getRequestsByStatus(CardRequest.RequestStatus.valueOf(status.toUpperCase()), pageable)
                : cardService.getAllRequests(pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(result)));
    }

    @GetMapping("/requests/my")
    @Operation(summary = "Get my card requests")
    public ResponseEntity<ApiResponse<PagedResponse<CardDtos.CardRequestResponse>>> myRequests(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(cardService.getRequestsByUser(user.getUserId(), PageRequest.of(page, size, Sort.by("createdAt").descending())))));
    }

    @PutMapping("/requests/{id}/review")
    @PreAuthorize("hasAnyRole('CORP_ADMIN','ADMIN','ISSUER_OPS')")
    @Operation(summary = "Approve or reject a card request")
    public ResponseEntity<ApiResponse<CardDtos.CardRequestResponse>> reviewRequest(
            @PathVariable Long id,
            @Valid @RequestBody CardDtos.ReviewRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Request reviewed", cardService.reviewRequest(id, req, user.getUserId())));
    }

    @PostMapping("/issuance")
    @PreAuthorize("hasAnyRole('ISSUER_OPS','ADMIN')")
    @Operation(summary = "Issue a card (IssuerOps)")
    public ResponseEntity<ApiResponse<CardDtos.CardAccountResponse>> issueCard(
            @Valid @RequestBody CardDtos.IssueCardRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Card issued", cardService.issueCard(req, user.getUserId())));
    }

    @PostMapping("/accounts/{id}/activate")
    @Operation(summary = "Activate a card")
    public ResponseEntity<ApiResponse<CardDtos.CardAccountResponse>> activate(
            @PathVariable Long id,
            @Valid @RequestBody CardDtos.ActivateCardRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Card activated", cardService.activateCard(id, req, user.getUserId())));
    }

    @PutMapping("/accounts/{id}/status")
    @PreAuthorize("hasAnyRole('ISSUER_OPS','ADMIN','CORP_ADMIN')")
    @Operation(summary = "Suspend, resume, or close a card")
    public ResponseEntity<ApiResponse<CardDtos.CardAccountResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody CardDtos.UpdateCardStatusRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Card status updated", cardService.updateCardStatus(id, req, user.getUserId())));
    }

    @PutMapping("/accounts/{id}/limit")
    @PreAuthorize("hasAnyRole('ISSUER_OPS','ADMIN','CORP_ADMIN')")
    @Operation(summary = "Update card credit limit")
    public ResponseEntity<ApiResponse<CardDtos.CardAccountResponse>> updateLimit(
            @PathVariable Long id,
            @Valid @RequestBody CardDtos.UpdateLimitRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Limit updated", cardService.updateLimit(id, req, user.getUserId())));
    }

    @GetMapping("/accounts/{id}")
    @Operation(summary = "Get card account by ID")
    public ResponseEntity<ApiResponse<CardDtos.CardAccountResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(cardService.getAccountById(id)));
    }

    @GetMapping("/accounts/my")
    @Operation(summary = "Get my card accounts")
    public ResponseEntity<ApiResponse<PagedResponse<CardDtos.CardAccountResponse>>> myAccounts(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(cardService.getAccountsByUser(user.getUserId(), PageRequest.of(page, size)))));
    }

    @GetMapping("/accounts/program/{programId}")
    @PreAuthorize("hasAnyRole('CORP_ADMIN','ADMIN','ISSUER_OPS','FINANCE')")
    @Operation(summary = "Get card accounts by program")
    public ResponseEntity<ApiResponse<PagedResponse<CardDtos.CardAccountResponse>>> byProgram(
            @PathVariable Long programId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(cardService.getAccountsByProgram(programId, PageRequest.of(page, size)))));
    }
}
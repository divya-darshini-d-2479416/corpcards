package com.corpcards.modules.disputes.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.common.response.PagedResponse;
import com.corpcards.modules.disputes.dto.DisputeDtos;
import com.corpcards.modules.disputes.service.DisputeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.corpcards.security.CustomUserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/disputes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "08. Disputes & Chargebacks", description = "Dispute intake, documents, status tracking (Reference)")
public class DisputeController {

    private final DisputeService disputeService;

    @PostMapping
    @Operation(summary = "Open a dispute")
    public ResponseEntity<ApiResponse<DisputeDtos.DisputeCaseResponse>> open(
            @Valid @RequestBody DisputeDtos.OpenDisputeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Dispute opened", disputeService.openDispute(req)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('COMPLIANCE','ADMIN','ISSUER_OPS','CORP_ADMIN','MANAGER','FINANCE')")
    @Operation(summary = "Update dispute status")
    public ResponseEntity<ApiResponse<DisputeDtos.DisputeCaseResponse>> updateStatus(
            @PathVariable Long id, @Valid @RequestBody DisputeDtos.UpdateDisputeStatusRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", disputeService.updateStatus(id, req)));
    }

    @PostMapping("/{id}/documents")
    @Operation(summary = "Add document to dispute case")
    public ResponseEntity<ApiResponse<DisputeDtos.DisputeDocumentResponse>> addDocument(
            @PathVariable Long id, @Valid @RequestBody DisputeDtos.AddDocumentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document added", disputeService.addDocument(id, req)));
    }

    @GetMapping("/open")
    @PreAuthorize("hasAnyRole('COMPLIANCE','ADMIN','ISSUER_OPS','CORP_ADMIN','FINANCE')")
    @Operation(summary = "Get all disputes")
    public ResponseEntity<ApiResponse<PagedResponse<DisputeDtos.DisputeCaseResponse>>> open(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(disputeService.getAllCases(PageRequest.of(page, size)))));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER')")
    @Operation(summary = "Get my disputes")
    public ResponseEntity<ApiResponse<PagedResponse<DisputeDtos.DisputeCaseResponse>>> myDisputes(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(disputeService.getMyDisputes(userDetails.getUserId(), PageRequest.of(page, size)))));
    }

    @GetMapping("/{id}/documents")
    @Operation(summary = "Get documents for a dispute case")
    public ResponseEntity<ApiResponse<List<DisputeDtos.DisputeDocumentResponse>>> docs(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(disputeService.getDocuments(id)));
    }
}

package com.corpcards.modules.compliance.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.common.response.PagedResponse;
import com.corpcards.modules.compliance.dto.ComplianceDtos;
import com.corpcards.modules.compliance.service.ComplianceService;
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
@RequestMapping("/compliance")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "09. Compliance, Policy & Audit", description = "Policy rules, breaches, dispositions, audit trail")
public class ComplianceController {

    private final ComplianceService complianceService;

    @PostMapping("/programs/{programId}/rules")
    @PreAuthorize("hasAnyRole('COMPLIANCE','ADMIN','CORP_ADMIN')")
    @Operation(summary = "Create a policy rule for a program")
    public ResponseEntity<ApiResponse<ComplianceDtos.PolicyRuleResponse>> createRule(
            @PathVariable Long programId, @Valid @RequestBody ComplianceDtos.CreatePolicyRuleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Policy rule created", complianceService.createRule(programId, req)));
    }

    @GetMapping("/programs/{programId}/rules")
    @Operation(summary = "Get policy rules for a program")
    public ResponseEntity<ApiResponse<List<ComplianceDtos.PolicyRuleResponse>>> getRules(@PathVariable Long programId) {
        return ResponseEntity.ok(ApiResponse.success(complianceService.getRulesByProgram(programId)));
    }

    @GetMapping("/breaches")
    @PreAuthorize("hasAnyRole('COMPLIANCE','ADMIN')")
    @Operation(summary = "Get undisposed breaches")
    public ResponseEntity<ApiResponse<PagedResponse<ComplianceDtos.BreachResponse>>> getBreaches(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(complianceService.getUndisposedBreaches(PageRequest.of(page, size, Sort.by("createdAt").descending())))));
    }

    @GetMapping("/reports/{reportId}/breaches")
    @Operation(summary = "Get breaches for a report")
    public ResponseEntity<ApiResponse<PagedResponse<ComplianceDtos.BreachResponse>>> getBreachesByReport(
            @PathVariable Long reportId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(complianceService.getBreachesByReport(reportId, PageRequest.of(page, size)))));
    }

    @PutMapping("/breaches/{id}/dispose")
    @PreAuthorize("hasAnyRole('COMPLIANCE','ADMIN')")
    @Operation(summary = "Dispose (justify/waive/reject) a breach")
    public ResponseEntity<ApiResponse<ComplianceDtos.BreachResponse>> dispose(
            @PathVariable Long id,
            @Valid @RequestBody ComplianceDtos.DisposeBreachRequest req,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success("Breach disposed", complianceService.disposeBreach(id, req, user.getUserId())));
    }
}

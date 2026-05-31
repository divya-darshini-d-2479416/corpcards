package com.corpcards.modules.compliance.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.common.response.PagedResponse;
import com.corpcards.modules.compliance.entity.Breach;
import com.corpcards.modules.compliance.service.BreachService;
import com.corpcards.modules.compliance.service.PolicyCheckService;
import com.corpcards.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/breaches")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "09. Breaches", description = "Policy breach tracking and disposition")
public class BreachController {

    private final BreachService breachService;
    private final PolicyCheckService policyCheckService;

    @GetMapping
    @PreAuthorize("hasAnyRole('COMPLIANCE','ADMIN','MANAGER','FINANCE')")
    @Operation(summary = "Get all undisposed breaches")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(breachService.getAllBreaches(
                        PageRequest.of(page, size, Sort.by("createdAt").descending())))));
    }

    @PutMapping("/{id}/dispose")
    @PreAuthorize("hasAnyRole('COMPLIANCE','ADMIN')")
    @Operation(summary = "Dispose a breach")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dispose(
            @PathVariable Long id,
            @RequestParam Breach.BreachDisposition disposition,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("Breach disposed",
                breachService.dispose(id, userDetails.getUserId(), disposition)));
    }

    @PostMapping("/scan")
    @PreAuthorize("hasAnyRole('COMPLIANCE','ADMIN')")
    @Operation(summary = "Scan all existing transactions against policy rules")
    public ResponseEntity<ApiResponse<Map<String, Object>>> scanAll() {
        int count = policyCheckService.scanAllTransactions();
        Map<String, Object> result = new HashMap<>();
        result.put("breachesCreated", count);
        result.put("message", count + " new breach" + (count != 1 ? "es" : "") + " found and created");
        return ResponseEntity.ok(ApiResponse.success("Scan complete", result));
    }
}
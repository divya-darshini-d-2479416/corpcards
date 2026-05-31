package com.corpcards.modules.analytics.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.common.response.PagedResponse;
import com.corpcards.modules.analytics.entity.ProgramReport;
import com.corpcards.modules.analytics.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "10. Analytics & Program KPIs", description = "Spend analytics, breach rates, utilization, top MCCs")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @PostMapping("/programs/{programId}/generate")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN','CORP_ADMIN')")
    @Operation(summary = "Generate KPI report for a program")
    public ResponseEntity<ApiResponse<ProgramReport>> generate(
            @PathVariable Long programId,
            @RequestParam Long orgId,
            @RequestParam(defaultValue = "CURRENT") String periodLabel) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("KPI report generated",
                        analyticsService.generateProgramKPIs(orgId, programId, periodLabel)));
    }

    @GetMapping("/programs/{programId}")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN','CORP_ADMIN','COMPLIANCE')")
    @Operation(summary = "Get analytics reports for a program")
    public ResponseEntity<ApiResponse<PagedResponse<ProgramReport>>> byProgram(
            @PathVariable Long programId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(analyticsService.getByProgram(programId,
                        PageRequest.of(page, size, Sort.by("generatedDate").descending())))));
    }

    @GetMapping("/orgs/{orgId}")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN','CORP_ADMIN')")
    @Operation(summary = "Get analytics reports for an organization")
    public ResponseEntity<ApiResponse<PagedResponse<ProgramReport>>> byOrg(
            @PathVariable Long orgId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(analyticsService.getByOrg(orgId,
                        PageRequest.of(page, size, Sort.by("generatedDate").descending())))));
    }
}

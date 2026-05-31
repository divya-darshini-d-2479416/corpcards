package com.corpcards.modules.statements.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.common.response.PagedResponse;
import com.corpcards.modules.statements.entity.*;
import com.corpcards.modules.statements.service.StatementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/statements")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "07. Statements, Settlement & Exports", description = "Card and program statements, GL/ERP exports (Reference)")
public class StatementController {

    private final StatementService statementService;

    @PostMapping("/cards/{cardAccountId}/generate")
    @PreAuthorize("hasAnyRole('ISSUER_OPS','ADMIN','FINANCE','CORP_ADMIN')")
    @Operation(summary = "Generate card statement for a period")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateCard(
            @PathVariable Long cardAccountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Statement stmt = statementService.generateCardStatement(cardAccountId, from, to);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Statement generated", toStatementDto(stmt)));
    }

    @GetMapping("/cards/{cardAccountId}")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN','ISSUER_OPS','CORP_ADMIN')")
    @Operation(summary = "Get card statements")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getCardStatements(
            @PathVariable Long cardAccountId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Page<Statement> stmts = statementService.getCardStatements(cardAccountId,
                PageRequest.of(page, size, Sort.by("periodStart").descending()));
        Page<Map<String, Object>> dtos = new PageImpl<>(
                stmts.getContent().stream().map(this::toStatementDto).collect(Collectors.toList()),
                stmts.getPageable(), stmts.getTotalElements());
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(dtos)));
    }

    @PostMapping("/programs/{programId}/generate")
    @PreAuthorize("hasAnyRole('ISSUER_OPS','ADMIN','FINANCE','CORP_ADMIN')")
    @Operation(summary = "Generate program statement")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateProgram(
            @PathVariable Long programId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        ProgramStatement ps = statementService.generateProgramStatement(programId, from, to);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Program statement generated", toProgStmtDto(ps)));
    }

    @GetMapping("/programs/{programId}")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN','ISSUER_OPS','CORP_ADMIN')")
    @Operation(summary = "Get program statements")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getProgramStatements(
            @PathVariable Long programId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Page<ProgramStatement> stmts = statementService.getProgramStatements(programId,
                PageRequest.of(page, size, Sort.by("periodStart").descending()));
        Page<Map<String, Object>> dtos = new PageImpl<>(
                stmts.getContent().stream().map(this::toProgStmtDto).collect(Collectors.toList()),
                stmts.getPageable(), stmts.getTotalElements());
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(dtos)));
    }

    @PostMapping("/exports/{reportId}")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    @Operation(summary = "Create export reference (ERP/GL/Tax)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createExport(
            @PathVariable Long reportId,
            @RequestParam ExportRef.ExportType type) {
        ExportRef export = statementService.createExport(reportId, type);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Export generated", toExportDto(export)));
    }

    @GetMapping("/exports")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    @Operation(summary = "Get all exports")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getExports(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Page<ExportRef> exports = statementService.getAllExports(
                PageRequest.of(page, size, Sort.by("exportDate").descending()));
        Page<Map<String, Object>> dtos = new PageImpl<>(
                exports.getContent().stream().map(this::toExportDto).collect(Collectors.toList()),
                exports.getPageable(), exports.getTotalElements());
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(dtos)));
    }

    private Map<String, Object> toStatementDto(Statement s) {
        Map<String, Object> m = new HashMap<>();
        m.put("statementId", s.getStatementId());
        m.put("cardAccountId", s.getCardAccount() != null ? s.getCardAccount().getCardAccountId() : null);
        m.put("periodStart", s.getPeriodStart() != null ? s.getPeriodStart().toString() : null);
        m.put("periodEnd", s.getPeriodEnd() != null ? s.getPeriodEnd().toString() : null);
        m.put("closingBalance", s.getClosingBalance() != null ? s.getClosingBalance() : BigDecimal.ZERO);
        m.put("minDue", s.getMinDue() != null ? s.getMinDue() : BigDecimal.ZERO);
        m.put("generatedDate", s.getGeneratedDate() != null ? s.getGeneratedDate().toString() : null);
        m.put("status", s.getStatus() != null ? s.getStatus().name() : null);
        return m;
    }

    private Map<String, Object> toProgStmtDto(ProgramStatement s) {
        Map<String, Object> m = new HashMap<>();
        m.put("progStmtId", s.getProgStmtId());
        m.put("programId", s.getProgram() != null ? s.getProgram().getProgramId() : null);
        m.put("periodStart", s.getPeriodStart() != null ? s.getPeriodStart().toString() : null);
        m.put("periodEnd", s.getPeriodEnd() != null ? s.getPeriodEnd().toString() : null);
        m.put("totalDue", s.getTotalDue() != null ? s.getTotalDue() : BigDecimal.ZERO);
        m.put("generatedDate", s.getGeneratedDate() != null ? s.getGeneratedDate().toString() : null);
        m.put("status", s.getStatus() != null ? s.getStatus().name() : null);
        return m;
    }

    private Map<String, Object> toExportDto(ExportRef e) {
        Map<String, Object> m = new HashMap<>();
        m.put("exportId", e.getExportId());
        m.put("reportId", e.getReportId());
        m.put("exportType", e.getExportType() != null ? e.getExportType().name() : null);
        m.put("payloadUri", e.getPayloadUri());
        m.put("exportDate", e.getExportDate() != null ? e.getExportDate().toString() : null);
        m.put("status", e.getStatus() != null ? e.getStatus().name() : null);
        return m;
    }
}
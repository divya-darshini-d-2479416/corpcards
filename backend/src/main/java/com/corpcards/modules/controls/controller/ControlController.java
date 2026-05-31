package com.corpcards.modules.controls.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.modules.controls.dto.ControlDtos;
import com.corpcards.modules.controls.service.ControlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "04. Card Controls & MCC Rules", description = "Per-card limits, velocity controls, MCC whitelist/blacklist")
public class ControlController {

    private final ControlService controlService;

    @PostMapping("/cards/accounts/{cardAccountId}/controls")
    @PreAuthorize("hasAnyRole('CORP_ADMIN','ADMIN','ISSUER_OPS')")
    @Operation(summary = "Add a control to a card")
    public ResponseEntity<ApiResponse<ControlDtos.CardControlResponse>> createControl(
            @PathVariable Long cardAccountId, @Valid @RequestBody ControlDtos.CreateCardControlRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Control created", controlService.createControl(cardAccountId, req)));
    }

    @GetMapping("/cards/accounts/{cardAccountId}/controls")
    @Operation(summary = "Get controls for a card")
    public ResponseEntity<ApiResponse<List<ControlDtos.CardControlResponse>>> getControls(@PathVariable Long cardAccountId) {
        return ResponseEntity.ok(ApiResponse.success(controlService.getControlsByCard(cardAccountId)));
    }

    @DeleteMapping("/controls/{controlId}")
    @PreAuthorize("hasAnyRole('CORP_ADMIN','ADMIN','ISSUER_OPS')")
    @Operation(summary = "Deactivate a control")
    public ResponseEntity<ApiResponse<Void>> deleteControl(@PathVariable Long controlId) {
        controlService.deleteControl(controlId);
        return ResponseEntity.ok(ApiResponse.success("Control deactivated", null));
    }

    @PostMapping("/programs/{programId}/mcc-rules")
    @PreAuthorize("hasAnyRole('CORP_ADMIN','ADMIN')")
    @Operation(summary = "Create MCC rule for a program")
    public ResponseEntity<ApiResponse<ControlDtos.MCCRuleResponse>> createMCCRule(
            @PathVariable Long programId, @Valid @RequestBody ControlDtos.CreateMCCRuleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("MCC rule created", controlService.createMCCRule(programId, req)));
    }

    @GetMapping("/programs/{programId}/mcc-rules")
    @Operation(summary = "Get MCC rules for a program")
    public ResponseEntity<ApiResponse<List<ControlDtos.MCCRuleResponse>>> getMCCRules(@PathVariable Long programId) {
        return ResponseEntity.ok(ApiResponse.success(controlService.getMCCRulesByProgram(programId)));
    }
}

package com.corpcards.modules.organizations.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.modules.organizations.dto.OrgDtos;
import com.corpcards.modules.organizations.service.OrganizationService;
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
@RequestMapping("/organizations")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "02. Organizations & Programs", description = "Corporate hierarchy, programs, departments")
public class OrganizationController {

    private final OrganizationService orgService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CORP_ADMIN')")
    @Operation(summary = "Create organization")
    public ResponseEntity<ApiResponse<OrgDtos.OrgResponse>> create(@Valid @RequestBody OrgDtos.CreateOrgRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Organization created", orgService.createOrg(req)));
    }

    @GetMapping
    @Operation(summary = "List all organizations")
    public ResponseEntity<ApiResponse<List<OrgDtos.OrgResponse>>> list() {
        return ResponseEntity.ok(ApiResponse.success(orgService.getAllOrgs()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get organization by ID")
    public ResponseEntity<ApiResponse<OrgDtos.OrgResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(orgService.getOrgById(id)));
    }

    @PostMapping("/{orgId}/programs")
    @PreAuthorize("hasAnyRole('ADMIN','CORP_ADMIN')")
    @Operation(summary = "Create a program for an organization")
    public ResponseEntity<ApiResponse<OrgDtos.ProgramResponse>> createProgram(
            @PathVariable Long orgId, @Valid @RequestBody OrgDtos.CreateProgramRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Program created", orgService.createProgram(orgId, req)));
    }

    @GetMapping("/{orgId}/programs")
    @Operation(summary = "List programs for an organization")
    public ResponseEntity<ApiResponse<List<OrgDtos.ProgramResponse>>> listPrograms(@PathVariable Long orgId) {
        return ResponseEntity.ok(ApiResponse.success(orgService.getProgramsByOrg(orgId)));
    }

    @PostMapping("/{orgId}/departments")
    @PreAuthorize("hasAnyRole('ADMIN','CORP_ADMIN')")
    @Operation(summary = "Create a department")
    public ResponseEntity<ApiResponse<OrgDtos.DeptResponse>> createDept(
            @PathVariable Long orgId, @Valid @RequestBody OrgDtos.CreateDeptRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Department created", orgService.createDepartment(orgId, req)));
    }

    @GetMapping("/{orgId}/departments")
    @Operation(summary = "List departments for an organization")
    public ResponseEntity<ApiResponse<List<OrgDtos.DeptResponse>>> listDepts(@PathVariable Long orgId) {
        return ResponseEntity.ok(ApiResponse.success(orgService.getDeptsByOrg(orgId)));
    }

    @PostMapping("/roles")
    @PreAuthorize("hasAnyRole('ADMIN','CORP_ADMIN')")
    @Operation(summary = "Assign role to user in org/program")
    public ResponseEntity<ApiResponse<OrgDtos.UserOrgRoleResponse>> assignRole(
            @Valid @RequestBody OrgDtos.AssignRoleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Role assigned", orgService.assignRole(req)));
    }

    @GetMapping("/roles/user/{userId}")
    @Operation(summary = "Get roles for a user")
    public ResponseEntity<ApiResponse<List<OrgDtos.UserOrgRoleResponse>>> getUserRoles(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(orgService.getRolesByUser(userId)));
    }
}

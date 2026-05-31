package com.corpcards.modules.organizations.dto;

import com.corpcards.modules.organizations.entity.Program;
import com.corpcards.modules.organizations.entity.UserOrgRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class OrgDtos {

    @Data
    public static class CreateOrgRequest {
        @NotBlank private String legalName;
        private String taxId;
        private String addressJson;
    }

    @Data
    public static class OrgResponse {
        private Long orgId;
        private String legalName;
        private String taxId;
        private String addressJson;
        private String status;
        private String createdAt;
    }

    @Data
    public static class CreateProgramRequest {
        @NotBlank private String programName;
        @NotNull private Program.ProductType productType;
        private String currency = "USD";
    }

    @Data
    public static class ProgramResponse {
        private Long programId;
        private Long orgId;
        private String programName;
        private String productType;
        private String currency;
        private String status;
        private String createdAt;
    }

    @Data
    public static class CreateDeptRequest {
        @NotBlank private String name;
        private String costCenterCode;
    }

    @Data
    public static class DeptResponse {
        private Long deptId;
        private Long orgId;
        private String name;
        private String costCenterCode;
        private String status;
    }

    @Data
    public static class AssignRoleRequest {
        @NotNull private Long userId;
        @NotNull private Long orgId;
        private Long programId;
        @NotNull private UserOrgRole.OrgRole role;
    }

    @Data
    public static class UserOrgRoleResponse {
        private Long uorId;
        private Long userId;
        private Long orgId;
        private Long programId;
        private String role;
        private String status;
    }
}

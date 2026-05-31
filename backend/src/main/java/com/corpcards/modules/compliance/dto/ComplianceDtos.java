package com.corpcards.modules.compliance.dto;

import com.corpcards.modules.compliance.entity.Breach;
import com.corpcards.modules.compliance.entity.PolicyRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class ComplianceDtos {

    @Data
    public static class CreatePolicyRuleRequest {
        @NotBlank private String ruleName;
        @NotBlank private String ruleExpression;
        @NotNull private PolicyRule.RuleSeverity severity;
    }

    @Data
    public static class PolicyRuleResponse {
        private Long ruleId;
        private Long programId;
        private String ruleName;
        private String ruleExpression;
        private String severity;
        private String status;
        private String createdAt;
    }

    @Data
    public static class BreachResponse {
        private Long breachId;
        private Long reportId;
        private Long ruleId;
        private String ruleName;
        private String severity;
        private String notes;
        private String disposition;
        private Long disposedBy;
        private String disposedDate;
        private String createdAt;
    }

    @Data
    public static class DisposeBreachRequest {
        @NotNull private Breach.BreachDisposition disposition;
        private String notes;
    }
}

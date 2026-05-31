package com.corpcards.modules.controls.dto;

import com.corpcards.modules.controls.entity.CardControl;
import com.corpcards.modules.controls.entity.MCCRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

public class ControlDtos {

    @Data
    public static class CreateCardControlRequest {
        @NotNull private CardControl.ControlType controlType;
        @NotBlank private String valueJson;
        private LocalDate effectiveFrom;
        private LocalDate effectiveTo;
    }

    @Data
    public static class CardControlResponse {
        private Long controlId;
        private Long cardAccountId;
        private String controlType;
        private String valueJson;
        private String effectiveFrom;
        private String effectiveTo;
        private String status;
        private String createdAt;
    }

    @Data
    public static class CreateMCCRuleRequest {
        @NotBlank private String mcc;
        @NotNull private MCCRule.MCCAction action;
        private String notes;
    }

    @Data
    public static class MCCRuleResponse {
        private Long mccRuleId;
        private Long programId;
        private String mcc;
        private String action;
        private String notes;
        private String status;
        private String createdAt;
    }
}

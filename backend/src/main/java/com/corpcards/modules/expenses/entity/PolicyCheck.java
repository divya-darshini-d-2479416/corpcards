package com.corpcards.modules.expenses.entity;

import com.corpcards.common.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "policy_checks")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PolicyCheck extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_check_id")
    private Long policyCheckId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private ExpenseReport expenseReport;

    @Column(name = "rule_name", nullable = false, length = 100)
    private String ruleName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CheckResult result;

    @Column(length = 1000)
    private String details;

    @Column(name = "checked_date")
    @Builder.Default
    private LocalDateTime checkedDate = LocalDateTime.now();

    public enum CheckResult { PASS, FAIL }
}

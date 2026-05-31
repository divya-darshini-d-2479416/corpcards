package com.corpcards.modules.compliance.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.expenses.entity.ExpenseReport;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "breaches")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Breach extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "breach_id")
    private Long breachId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = true)
    private ExpenseReport expenseReport;

    @Column(name = "txn_id")
    private Long txnId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private PolicyRule policyRule;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PolicyRule.RuleSeverity severity;

    @Column(length = 1000)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private BreachDisposition disposition;

    @Column(name = "disposed_by")
    private Long disposedBy;

    @Column(name = "disposed_date")
    private LocalDateTime disposedDate;

    public enum BreachDisposition { JUSTIFIED, WAIVED, REJECTED }
}
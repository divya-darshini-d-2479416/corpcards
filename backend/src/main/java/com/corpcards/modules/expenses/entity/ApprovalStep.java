package com.corpcards.modules.expenses.entity;

import com.corpcards.common.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "approval_steps")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApprovalStep extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "step_id")
    private Long stepId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private ExpenseReport expenseReport;

    @Column(name = "approver_user_id", nullable = false)
    private Long approverUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Decision decision = Decision.PENDING;

    @Column(name = "decision_date")
    private LocalDateTime decisionDate;

    @Column(length = 500)
    private String remarks;

    @Column(name = "step_order")
    @Builder.Default
    private Integer stepOrder = 1;

    public enum Decision { PENDING, APPROVED, REJECTED }
}

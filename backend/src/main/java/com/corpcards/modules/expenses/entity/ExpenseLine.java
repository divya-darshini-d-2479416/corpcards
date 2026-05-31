package com.corpcards.modules.expenses.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.transactions.entity.CardTransaction;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "expense_lines")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExpenseLine extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "expense_line_id")
    private Long expenseLineId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "txn_id")
    private CardTransaction transaction; // nullable for out-of-pocket

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExpenseCategory category;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(length = 3)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "tax_amount", precision = 15, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "cost_center_code", length = 50)
    private String costCenterCode;

    @Column(length = 1000)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private LineStatus status = LineStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id")
    private ExpenseReport expenseReport;

    public enum ExpenseCategory { AIR, HOTEL, MEAL, MILEAGE, OTHER }
    public enum LineStatus { DRAFT, READY, POLICY_FAIL }
}

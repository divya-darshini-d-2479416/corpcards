package com.corpcards.modules.statements.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.cards.entity.CardAccount;
import com.corpcards.modules.organizations.entity.Program;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "statements")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Statement extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "statement_id")
    private Long statementId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_account_id", nullable = false)
    private CardAccount cardAccount;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "closing_balance", precision = 15, scale = 2)
    private BigDecimal closingBalance;

    @Column(name = "min_due", precision = 15, scale = 2)
    private BigDecimal minDue;

    @Column(name = "generated_date")
    @Builder.Default
    private LocalDateTime generatedDate = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatementStatus status = StatementStatus.OPEN;

    public enum StatementStatus { OPEN, CLOSED }
}

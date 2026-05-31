package com.corpcards.modules.statements.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.organizations.entity.Program;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "program_statements")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProgramStatement extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prog_stmt_id")
    private Long progStmtId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "total_due", precision = 15, scale = 2)
    private BigDecimal totalDue;

    @Column(name = "generated_date")
    @Builder.Default
    private LocalDateTime generatedDate = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ProgStmtStatus status = ProgStmtStatus.OPEN;

    public enum ProgStmtStatus { OPEN, CLOSED }
}

package com.corpcards.modules.disputes.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.transactions.entity.CardTransaction;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "dispute_cases")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DisputeCase extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "case_id")
    private Long caseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "txn_id", nullable = false)
    private CardTransaction transaction;

    @Column(name = "reason_code", length = 20)
    private String reasonCode;

    @Column(length = 1000)
    private String description;

    @Column(name = "opened_date")
    @Builder.Default
    private LocalDateTime openedDate = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(20)")
    @Builder.Default
    private DisputeStatus status = DisputeStatus.OPEN;

    public enum DisputeStatus { OPEN, UNDER_REVIEW, APPROVED, REJECTED, CLOSED }
}

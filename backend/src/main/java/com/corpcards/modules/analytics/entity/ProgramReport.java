package com.corpcards.modules.analytics.entity;

import com.corpcards.common.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "program_reports")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProgramReport extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long reportId;

    @Column(nullable = false, length = 30)
    private String scope;

    @Column(columnDefinition = "TEXT")
    private String metrics; // JSON: Spend, Utilization, BreachRate, ApprovalTAT, ReceiptAttachRate

    @Column(name = "generated_date")
    @Builder.Default
    private LocalDateTime generatedDate = LocalDateTime.now();

    @Column(name = "org_id")
    private Long orgId;

    @Column(name = "program_id")
    private Long programId;

    @Column(name = "period_label", length = 50)
    private String periodLabel;
}

package com.corpcards.modules.statements.entity;

import com.corpcards.common.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "export_refs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExportRef extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "export_id")
    private Long exportId;

    @Column(name = "report_id")
    private Long reportId;

    @Column(name = "prog_stmt_id")
    private Long progStmtId;

    @Enumerated(EnumType.STRING)
    @Column(name = "export_type", nullable = false, length = 20)
    private ExportType exportType;

    @Column(name = "payload_uri", length = 500)
    private String payloadUri;

    @Column(name = "export_date")
    @Builder.Default
    private LocalDateTime exportDate = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ExportStatus status = ExportStatus.GENERATED;

    public enum ExportType { ERP, GL, TAX }
    public enum ExportStatus { GENERATED, POSTED, FAILED }
}

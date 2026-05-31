package com.corpcards.modules.controls.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.organizations.entity.Program;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "mcc_rules", indexes = {
    @Index(name = "idx_mcc_program", columnList = "program_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MCCRule extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mcc_rule_id")
    private Long mccRuleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @Column(nullable = false, length = 10)
    private String mcc;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MCCAction action;

    @Column(length = 500)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private MCCStatus status = MCCStatus.ACTIVE;

    public enum MCCAction { ALLOW, BLOCK, FLAG }
    public enum MCCStatus { ACTIVE, INACTIVE }
}

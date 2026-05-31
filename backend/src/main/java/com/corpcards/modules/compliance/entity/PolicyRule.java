package com.corpcards.modules.compliance.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.organizations.entity.Program;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "policy_rules")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PolicyRule extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rule_id")
    private Long ruleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @Column(name = "rule_expression", nullable = false, columnDefinition = "TEXT")
    private String ruleExpression;

    @Column(name = "rule_name", nullable = false, length = 200)
    private String ruleName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private RuleSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RuleStatus status = RuleStatus.ACTIVE;

    public enum RuleSeverity { INFO, FLAG, BLOCK }
    public enum RuleStatus { ACTIVE, INACTIVE }
}

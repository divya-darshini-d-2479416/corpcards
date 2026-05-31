package com.corpcards.modules.organizations.entity;

import com.corpcards.common.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_org_roles", indexes = {
    @Index(name = "idx_uor_user", columnList = "user_id"),
    @Index(name = "idx_uor_org", columnList = "org_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserOrgRole extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "uor_id")
    private Long uorId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "org_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id")
    private Program program;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrgRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RoleStatus status = RoleStatus.ACTIVE;

    public enum OrgRole { EMPLOYEE, APPROVER, CORP_ADMIN, FINANCE }
    public enum RoleStatus { ACTIVE, INACTIVE }
}

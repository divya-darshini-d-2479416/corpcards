package com.corpcards.modules.organizations.entity;

import com.corpcards.common.audit.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "organizations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Organization extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "org_id")
    private Long orgId;

    @NotBlank
    @Column(name = "legal_name", nullable = false, length = 255)
    private String legalName;

    @Column(name = "tax_id", length = 50)
    private String taxId;

    @Column(name = "address_json", columnDefinition = "TEXT")
    private String addressJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrgStatus status = OrgStatus.ACTIVE;

    public enum OrgStatus { ACTIVE, INACTIVE, SUSPENDED }
}

package com.corpcards.modules.controls.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.cards.entity.CardAccount;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "card_controls")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CardControl extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "control_id")
    private Long controlId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_account_id", nullable = false)
    private CardAccount cardAccount;

    @Enumerated(EnumType.STRING)
    @Column(name = "control_type", nullable = false, length = 30)
    private ControlType controlType;

    @Column(name = "value_json", columnDefinition = "TEXT")
    private String valueJson;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ControlStatus status = ControlStatus.ACTIVE;

    public enum ControlType { PER_TXN_LIMIT, DAILY_LIMIT, MONTHLY_LIMIT, GEO, MERCHANT }
    public enum ControlStatus { ACTIVE, INACTIVE }
}

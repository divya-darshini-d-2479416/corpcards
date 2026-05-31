package com.corpcards.modules.cards.entity;

import com.corpcards.common.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "card_activations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CardActivation extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "activation_id")
    private Long activationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_account_id", nullable = false)
    private CardAccount cardAccount;

    @Enumerated(EnumType.STRING)
    @Column(name = "activation_method", nullable = false, length = 20)
    private ActivationMethod activationMethod;

    @Column(name = "activation_date")
    @Builder.Default
    private LocalDateTime activationDate = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ActivationStatus status = ActivationStatus.COMPLETED;

    public enum ActivationMethod { PORTAL, IVR, API }
    public enum ActivationStatus { PENDING, COMPLETED, FAILED }
}

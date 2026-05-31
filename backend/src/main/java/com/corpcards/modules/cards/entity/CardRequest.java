package com.corpcards.modules.cards.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.organizations.entity.Organization;
import com.corpcards.modules.organizations.entity.Program;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "card_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CardRequest extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "org_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @Column(name = "requested_for_user_id", nullable = false)
    private Long requestedForUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "card_type", nullable = false, length = 20)
    private CardType cardType;

    @Column(length = 1000)
    private String justification;

    @DecimalMin("0.01")
    @Column(name = "requested_limit", precision = 15, scale = 2)
    private BigDecimal requestedLimit;

    @Column(name = "requested_date")
    @Builder.Default
    private LocalDate requestedDate = LocalDate.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RequestStatus status = RequestStatus.SUBMITTED;

    @Column(name = "reviewer_user_id")
    private Long reviewerUserId;

    @Column(name = "review_remarks", length = 500)
    private String reviewRemarks;

    public enum CardType { PLASTIC, VIRTUAL }
    public enum RequestStatus { SUBMITTED, APPROVED, REJECTED, ISSUED }
}

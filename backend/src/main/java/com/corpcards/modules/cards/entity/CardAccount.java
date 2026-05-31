package com.corpcards.modules.cards.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.organizations.entity.Organization;
import com.corpcards.modules.organizations.entity.Program;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "card_accounts", indexes = {
    @Index(name = "idx_card_holder", columnList = "holder_user_id"),
    @Index(name = "idx_card_program", columnList = "program_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CardAccount extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "card_account_id")
    private Long cardAccountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "org_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @Column(name = "card_ref", nullable = false, length = 30)
    private String cardRef; // Masked PAN or Token — never store real PAN

    @Enumerated(EnumType.STRING)
    @Column(name = "card_type", nullable = false, length = 20)
    private CardRequest.CardType cardType;

    @Column(name = "holder_user_id", nullable = false)
    private Long holderUserId;

    @Column(name = "credit_limit", precision = 15, scale = 2)
    private BigDecimal creditLimit;

    @Column(name = "available_limit", precision = 15, scale = 2)
    private BigDecimal availableLimit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CardStatus status = CardStatus.ISSUED;

    @Column(name = "open_date")
    @Builder.Default
    private LocalDate openDate = LocalDate.now();

    @Column(name = "close_date")
    private LocalDate closeDate;

    public enum CardStatus { ISSUED, ACTIVE, SUSPENDED, CLOSED }
}

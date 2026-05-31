package com.corpcards.modules.transactions.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.cards.entity.CardAccount;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "card_transactions", indexes = {
    @Index(name = "idx_txn_card", columnList = "card_account_id"),
    @Index(name = "idx_txn_date", columnList = "txn_date")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CardTransaction extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "txn_id")
    private Long txnId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_account_id", nullable = false)
    private CardAccount cardAccount;

    @Column(name = "txn_date", nullable = false)
    private LocalDate txnDate;

    @Column(name = "post_date")
    private LocalDate postDate;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(length = 3)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "merchant_name", length = 200)
    private String merchantName;

    @Column(name = "merchant_country", length = 3)
    private String merchantCountry;

    @Column(length = 10)
    private String mcc;

    @Column(name = "auth_code", length = 20)
    private String authCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TxnStatus status = TxnStatus.POSTED;

    public enum TxnStatus { POSTED, REVERSED, DISPUTED }
}

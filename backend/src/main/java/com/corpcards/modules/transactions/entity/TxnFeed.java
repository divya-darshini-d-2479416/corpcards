package com.corpcards.modules.transactions.entity;

import com.corpcards.common.audit.AuditableEntity;
import com.corpcards.modules.cards.entity.CardAccount;
import com.corpcards.modules.organizations.entity.Program;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "txn_feeds")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TxnFeed extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "feed_id")
    private Long feedId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @Column(nullable = false, length = 30)
    private String source;

    @Column(name = "received_date")
    @Builder.Default
    private LocalDateTime receivedDate = LocalDateTime.now();

    @Column(name = "row_count")
    private Integer rowCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private FeedStatus status = FeedStatus.LOADED;

    public enum FeedStatus { LOADED, PROCESSED, FAILED }
}

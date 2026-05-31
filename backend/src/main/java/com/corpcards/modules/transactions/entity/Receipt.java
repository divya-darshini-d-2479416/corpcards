package com.corpcards.modules.transactions.entity;

import com.corpcards.common.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "receipts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Receipt extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "receipt_id")
    private Long receiptId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "txn_id", nullable = false)
    private CardTransaction transaction;

    @Column(name = "file_uri", nullable = false, length = 500)
    private String fileUri;

    @Column(name = "ocr_json", columnDefinition = "TEXT")
    private String ocrJson; // OCR placeholder

    @Column(name = "uploaded_by")
    private Long uploadedBy;

    @Column(name = "uploaded_date")
    @Builder.Default
    private LocalDateTime uploadedDate = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ReceiptStatus status = ReceiptStatus.ATTACHED;

    public enum ReceiptStatus { ATTACHED, VERIFIED, REJECTED }
}

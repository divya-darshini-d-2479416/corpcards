package com.corpcards.modules.disputes.entity;

import com.corpcards.common.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "dispute_documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DisputeDocument extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dispute_doc_id")
    private Long disputeDocId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private DisputeCase disputeCase;

    @Enumerated(EnumType.STRING)
    @Column(name = "doc_type", nullable = false, length = 20)
    private DocType docType;

    @Column(name = "file_uri", nullable = false, length = 500)
    private String fileUri;

    @Column(name = "uploaded_date")
    @Builder.Default
    private LocalDateTime uploadedDate = LocalDateTime.now();

    public enum DocType { RECEIPT, INVOICE, PROOF, LETTER }
}

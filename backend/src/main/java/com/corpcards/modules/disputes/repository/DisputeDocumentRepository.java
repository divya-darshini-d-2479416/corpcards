package com.corpcards.modules.disputes.repository;

import com.corpcards.modules.disputes.entity.DisputeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisputeDocumentRepository extends JpaRepository<DisputeDocument, Long> {
    List<DisputeDocument> findByDisputeCase_CaseIdAndDeletedFalse(Long caseId);
}

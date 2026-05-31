package com.corpcards.modules.compliance.repository;

import com.corpcards.modules.compliance.entity.Breach;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BreachRepository extends JpaRepository<Breach, Long> {
    Page<Breach> findByExpenseReport_ReportIdAndDeletedFalse(Long reportId, Pageable pageable);
    Page<Breach> findByDispositionIsNullAndDeletedFalse(Pageable pageable);
    Page<Breach> findByTxnIdAndDeletedFalse(Long txnId, Pageable pageable);
    boolean existsByTxnIdAndPolicyRule_RuleIdAndDeletedFalse(Long txnId, Long ruleId);
    boolean existsByExpenseReport_ReportIdAndPolicyRule_RuleIdAndDeletedFalse(Long reportId, Long ruleId);

    @Query("SELECT COUNT(b) FROM Breach b WHERE b.policyRule.program.programId = :programId AND b.deleted = false")
    long countByProgram(Long programId);
}
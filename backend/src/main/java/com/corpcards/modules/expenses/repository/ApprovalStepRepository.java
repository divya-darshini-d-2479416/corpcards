package com.corpcards.modules.expenses.repository;

import com.corpcards.modules.expenses.entity.ApprovalStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, Long> {
    List<ApprovalStep> findByExpenseReport_ReportIdOrderByStepOrder(Long reportId);
    Optional<ApprovalStep> findTopByExpenseReport_ReportIdAndDecisionOrderByStepOrder(Long reportId, ApprovalStep.Decision decision);
    List<ApprovalStep> findByApproverUserIdAndDecision(Long approverId, ApprovalStep.Decision decision);
}

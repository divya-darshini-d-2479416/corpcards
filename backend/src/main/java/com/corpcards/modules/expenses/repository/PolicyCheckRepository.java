package com.corpcards.modules.expenses.repository;

import com.corpcards.modules.expenses.entity.PolicyCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicyCheckRepository extends JpaRepository<PolicyCheck, Long> {
    List<PolicyCheck> findByExpenseReport_ReportId(Long reportId);
    List<PolicyCheck> findByExpenseReport_ReportIdAndResult(Long reportId, PolicyCheck.CheckResult result);
}

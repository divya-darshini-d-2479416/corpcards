package com.corpcards.modules.expenses.repository;

import com.corpcards.modules.expenses.entity.ExpenseReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseReportRepository extends JpaRepository<ExpenseReport, Long> {
    Page<ExpenseReport> findByUserIdAndDeletedFalse(Long userId, Pageable pageable);
    Page<ExpenseReport> findByStatusAndDeletedFalse(ExpenseReport.ReportStatus status, Pageable pageable);
    List<ExpenseReport> findByStatus(ExpenseReport.ReportStatus status);

    @Query("SELECT er FROM ExpenseReport er WHERE er.status = 'SUBMITTED' AND er.deleted = false")
    Page<ExpenseReport> findPendingForApprover(Long approverId, Pageable pageable);
}
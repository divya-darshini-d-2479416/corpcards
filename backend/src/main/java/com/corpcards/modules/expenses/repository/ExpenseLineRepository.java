package com.corpcards.modules.expenses.repository;

import com.corpcards.modules.expenses.entity.ExpenseLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseLineRepository extends JpaRepository<ExpenseLine, Long> {
    List<ExpenseLine> findByUserIdAndDeletedFalse(Long userId);
    List<ExpenseLine> findByExpenseReport_ReportIdAndDeletedFalse(Long reportId);
    List<ExpenseLine> findByStatusAndDeletedFalse(ExpenseLine.LineStatus status);
}

package com.corpcards.modules.compliance.service;

import com.corpcards.modules.compliance.entity.Breach;
import com.corpcards.modules.compliance.entity.PolicyRule;
import com.corpcards.modules.compliance.repository.BreachRepository;
import com.corpcards.modules.expenses.entity.ExpenseReport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class BreachService {

    private final BreachRepository breachRepo;

    @Transactional
    public Breach createTransactionBreach(Long txnId, PolicyRule rule, String notes) {
        Breach breach = Breach.builder()
                .txnId(txnId)
                .policyRule(rule)
                .severity(rule.getSeverity())
                .notes(notes)
                .build();
        return breachRepo.save(breach);
    }

    @Transactional(readOnly = true)
    public boolean breachExists(Long txnId, Long ruleId) {
        return breachRepo.existsByTxnIdAndPolicyRule_RuleIdAndDeletedFalse(txnId, ruleId);
    }

    @Transactional
    public Breach createReportBreach(ExpenseReport report, PolicyRule rule, String notes) {
        Breach breach = Breach.builder()
                .expenseReport(report)
                .policyRule(rule)
                .severity(rule.getSeverity())
                .notes(notes)
                .build();
        return breachRepo.save(breach);
    }

    @Transactional(readOnly = true)
    public boolean reportBreachExists(Long reportId, Long ruleId) {
        return breachRepo.existsByExpenseReport_ReportIdAndPolicyRule_RuleIdAndDeletedFalse(reportId, ruleId);
    }

    @Transactional(readOnly = true)
    public Page<Map<String, Object>> getAllBreaches(Pageable pageable) {
        return breachRepo.findByDispositionIsNullAndDeletedFalse(pageable)
                .map(this::toDto);
    }

    @Transactional
    public Map<String, Object> dispose(Long breachId, Long userId, Breach.BreachDisposition disposition) {
        Breach breach = breachRepo.findById(breachId)
                .orElseThrow(() -> new RuntimeException("Breach not found: " + breachId));
        breach.setDisposition(disposition);
        breach.setDisposedBy(userId);
        breach.setDisposedDate(LocalDateTime.now());
        return toDto(breachRepo.save(breach));
    }

    private Map<String, Object> toDto(Breach b) {
        Map<String, Object> m = new HashMap<>();
        m.put("breachId", b.getBreachId());
        m.put("txnId", b.getTxnId());
        m.put("reportId", b.getExpenseReport() != null ? b.getExpenseReport().getReportId() : null);
        m.put("ruleId", b.getPolicyRule() != null ? b.getPolicyRule().getRuleId() : null);
        m.put("ruleName", b.getPolicyRule() != null ? b.getPolicyRule().getRuleName() : null);
        m.put("severity", b.getSeverity() != null ? b.getSeverity().name() : null);
        m.put("notes", b.getNotes());
        m.put("disposition", b.getDisposition() != null ? b.getDisposition().name() : null);
        m.put("disposedBy", b.getDisposedBy());
        m.put("disposedDate", b.getDisposedDate() != null ? b.getDisposedDate().toString() : null);
        m.put("createdAt", b.getCreatedAt() != null ? b.getCreatedAt().toString() : null);
        return m;
    }
}
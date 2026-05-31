package com.corpcards.modules.analytics.service;

import com.corpcards.modules.analytics.entity.ProgramReport;
import com.corpcards.modules.analytics.repository.ProgramReportRepository;
import com.corpcards.modules.cards.repository.CardAccountRepository;
import com.corpcards.modules.compliance.repository.BreachRepository;
import com.corpcards.modules.expenses.repository.ExpenseReportRepository;
import com.corpcards.modules.transactions.repository.CardTransactionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ProgramReportRepository reportRepo;
    private final CardAccountRepository cardAccountRepo;
    private final CardTransactionRepository txnRepo;
    private final BreachRepository breachRepo;
    private final ExpenseReportRepository expenseReportRepo;
    private final ObjectMapper objectMapper;

    @Transactional
    public ProgramReport generateProgramKPIs(Long orgId, Long programId, String periodLabel) {
        Map<String, Object> metrics = new HashMap<>();
        try {
            long activeCards   = cardAccountRepo.countActiveByProgram(programId);
            long totalTxns     = txnRepo.countByProgram(programId);
            long breachCount   = breachRepo.countByProgram(programId);
            BigDecimal totalAmount = txnRepo.sumAmountByProgram(programId);
            BigDecimal creditLimit = cardAccountRepo.sumCreditLimitByProgram(programId);
            BigDecimal availLimit  = cardAccountRepo.sumAvailableLimitByProgram(programId);

            metrics.put("activeCards",        activeCards);
            metrics.put("totalTransactions",  totalTxns);
            metrics.put("breachCount",        breachCount);
            metrics.put("totalAmount",        totalAmount);
            metrics.put("periodLabel",        periodLabel);

            if (totalTxns > 0 && totalAmount != null) {
                metrics.put("avgAmount",
                        totalAmount.divide(BigDecimal.valueOf(totalTxns), 2, RoundingMode.HALF_UP));
            }

            if (creditLimit != null && creditLimit.compareTo(BigDecimal.ZERO) > 0 && availLimit != null) {
                BigDecimal used = creditLimit.subtract(availLimit);
                metrics.put("utilizationRate",
                        used.divide(creditLimit, 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100))
                            .setScale(2, RoundingMode.HALF_UP));
            }

            metrics.put("topMCCs", txnRepo.topMccByProgram(programId).stream()
                    .limit(5).map(row -> Map.of("mcc", row[0], "count", row[1], "totalAmount", row[2])).toList());
        } catch (Exception e) {
            log.warn("Could not compute all metrics: {}", e.getMessage());
        }

        String metricsJson;
        try {
            metricsJson = objectMapper.writeValueAsString(metrics);
        } catch (Exception e) {
            metricsJson = "{}";
        }

        ProgramReport report = ProgramReport.builder()
                .orgId(orgId).programId(programId).scope("PROGRAM")
                .periodLabel(periodLabel).metrics(metricsJson).build();
        return reportRepo.save(report);
    }

    @Transactional(readOnly = true)
    public Page<ProgramReport> getByProgram(Long programId, Pageable pageable) {
        return reportRepo.findByProgramIdAndDeletedFalse(programId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ProgramReport> getByOrg(Long orgId, Pageable pageable) {
        return reportRepo.findByOrgIdAndDeletedFalse(orgId, pageable);
    }
}

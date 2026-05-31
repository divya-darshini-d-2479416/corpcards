//package com.corpcards.modules.compliance.service;
//
//import com.corpcards.modules.compliance.entity.PolicyRule;
//import com.corpcards.modules.compliance.repository.PolicyRuleRepository;
//import com.corpcards.modules.expenses.entity.ExpenseLine;
//import com.corpcards.modules.expenses.entity.ExpenseReport;
//import com.corpcards.modules.expenses.repository.ExpenseLineRepository;
//import com.corpcards.modules.expenses.repository.ExpenseReportRepository;
//import com.corpcards.modules.notifications.entity.Notification;
//import com.corpcards.modules.notifications.service.NotificationService;
//import com.corpcards.modules.transactions.entity.CardTransaction;
//import com.corpcards.modules.transactions.repository.CardTransactionRepository;
//import com.corpcards.modules.identity.entity.User;
//import com.corpcards.modules.identity.repository.UserRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.util.List;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class PolicyCheckService {
//
//    private final PolicyRuleRepository policyRuleRepo;
//    private final BreachService breachService;
//    private final NotificationService notificationService;
//    private final UserRepository userRepo;
//    private final CardTransactionRepository txnRepo;
//    private final ExpenseLineRepository expenseLineRepo;
//    private final ExpenseReportRepository expenseReportRepo;
//
//    // Called after every new transaction
//    @Transactional
//    public void checkTransaction(CardTransaction txn) {
//        try {
//            Long programId = txn.getCardAccount().getProgram().getProgramId();
//            if (programId == null) return;
//            List<PolicyRule> rules = policyRuleRepo
//                    .findByProgram_ProgramIdAndStatusAndDeletedFalse(programId, PolicyRule.RuleStatus.ACTIVE);
//            for (PolicyRule rule : rules) {
//                if (evaluateRule(rule.getRuleExpression(), txn.getAmount())) {
//                    if (!breachService.breachExists(txn.getTxnId(), rule.getRuleId())) {
//                        String notes = buildNotes(txn, rule);
//                        breachService.createTransactionBreach(txn.getTxnId(), rule, notes);
//                        notifyBreach(txn, rule, notes);
//                        log.info("Breach created: txn={}, rule={}, sev={}", txn.getTxnId(), rule.getRuleName(), rule.getSeverity());
//                    }
//                }
//            }
//        } catch (Exception e) {
//            log.error("Policy check failed txn {}: {}", txn.getTxnId(), e.getMessage(), e);
//        }
//    }
//
//    // Scan ALL existing transactions AND expense report lines — called from admin Breaches page
//    @Transactional
//    public int scanAllTransactions() {
//        int count = 0;
//
//        // --- Scan card transactions ---
//        for (CardTransaction txn : txnRepo.findAll()) {
//            try {
//                Long programId = txn.getCardAccount().getProgram().getProgramId();
//                if (programId == null) continue;
//                List<PolicyRule> rules = policyRuleRepo
//                        .findByProgram_ProgramIdAndStatusAndDeletedFalse(programId, PolicyRule.RuleStatus.ACTIVE);
//                for (PolicyRule rule : rules) {
//                    if (evaluateRule(rule.getRuleExpression(), txn.getAmount())) {
//                        if (!breachService.breachExists(txn.getTxnId(), rule.getRuleId())) {
//                            String notes = buildNotes(txn, rule);
//                            breachService.createTransactionBreach(txn.getTxnId(), rule, notes);
//                            notifyBreach(txn, rule, notes);
//                            count++;
//                        }
//                    }
//                }
//            } catch (Exception e) {
//                log.error("Scan failed txn {}: {}", txn.getTxnId(), e.getMessage());
//            }
//        }
//
//        // --- Scan expense report lines (submitted/approved reports) ---
//        List<PolicyRule> allActiveRules = policyRuleRepo.findByStatusAndDeletedFalse(PolicyRule.RuleStatus.ACTIVE);
//        for (ExpenseReport report : expenseReportRepo.findByStatus(ExpenseReport.ReportStatus.SUBMITTED)) {
//            for (ExpenseLine line : expenseLineRepo.findByExpenseReport_ReportIdAndDeletedFalse(report.getReportId())) {
//                List<PolicyRule> rules = allActiveRules;
//                if (line.getTransaction() != null) {
//                    try {
//                        Long programId = line.getTransaction().getCardAccount().getProgram().getProgramId();
//                        rules = policyRuleRepo.findByProgram_ProgramIdAndStatusAndDeletedFalse(
//                                programId, PolicyRule.RuleStatus.ACTIVE);
//                    } catch (Exception ignored) {}
//                }
//                for (PolicyRule rule : rules) {
//                    try {
//                        if (evaluateRule(rule.getRuleExpression(), line.getAmount())) {
//                            if (!breachService.reportBreachExists(report.getReportId(), rule.getRuleId())) {
//                                String notes = String.format(
//                                        "Expense line ₹%s (%s) in report #%d violated rule '%s'",
//                                        line.getAmount().toPlainString(), line.getCategory().name(),
//                                        report.getReportId(), rule.getRuleName());
//                                breachService.createReportBreach(report, rule, notes);
//                                count++;
//                            }
//                        }
//                    } catch (Exception e) {
//                        log.error("Scan failed expense line {}: {}", line.getExpenseLineId(), e.getMessage());
//                    }
//                }
//            }
//        }
//
//        log.info("Scan complete: {} breaches created", count);
//        return count;
//    }
//
//    private String buildNotes(CardTransaction txn, PolicyRule rule) {
//        return String.format("Transaction #%d (₹%s at %s) violated rule '%s'",
//                txn.getTxnId(), txn.getAmount().toPlainString(),
//                txn.getMerchantName(), rule.getRuleName());
//    }
//
//    private boolean evaluateRule(String expression, BigDecimal amount) {
//        try {
//            String[] parts = normalizeExpression(expression);
//            if (parts.length == 3 && parts[0].equals("amount")) {
//                BigDecimal val = new BigDecimal(parts[2]);
//                return switch (parts[1]) {
//                    case ">"  -> amount.compareTo(val) > 0;
//                    case ">=" -> amount.compareTo(val) >= 0;
//                    case "<"  -> amount.compareTo(val) < 0;
//                    case "<=" -> amount.compareTo(val) <= 0;
//                    case "==" -> amount.compareTo(val) == 0;
//                    case "!=" -> amount.compareTo(val) != 0;
//                    default   -> false;
//                };
//            }
//        } catch (Exception e) {
//            log.warn("Rule eval failed '{}': {}", expression, e.getMessage());
//        }
//        return false;
//    }
//
//    // Normalizes "amount>5000", "amount>=5000", "amount > 5000" → ["amount", ">", "5000"]
//    private String[] normalizeExpression(String expression) {
//        String e = expression.trim()
//                .replaceAll("\\s*>=\\s*", " >= ")
//                .replaceAll("\\s*<=\\s*", " <= ")
//                .replaceAll("\\s*!=\\s*", " != ")
//                .replaceAll("\\s*==\\s*", " == ")
//                .replaceAll("\\s*>\\s*(?!=)", " > ")
//                .replaceAll("\\s*<\\s*(?!=)", " < ")
//                .replaceAll("\\s+", " ").trim();
//        return e.split(" ");
//    }
//
//    private void notifyBreach(CardTransaction txn, PolicyRule rule, String notes) {
//        String msg = "⚠️ Policy Breach: " + notes + " [" + rule.getSeverity().name() + "]";
//
//        // Always notify card holder (employee)
//        notificationService.send(txn.getCardAccount().getHolderUserId(), msg,
//                Notification.NotificationCategory.POLICY, txn.getTxnId(), "TRANSACTION");
//
//        // Always notify Admin
//        notifyByRole(User.UserRole.ADMIN, msg, txn.getTxnId());
//
//        // INFO → no extra notification
//        // FLAG → notify Manager
//        if (rule.getSeverity() == PolicyRule.RuleSeverity.FLAG ||
//                rule.getSeverity() == PolicyRule.RuleSeverity.BLOCK) {
//            notifyByRole(User.UserRole.MANAGER, msg, txn.getTxnId());
//        }
//        // BLOCK → notify Compliance
//        if (rule.getSeverity() == PolicyRule.RuleSeverity.BLOCK) {
//            notifyByRole(User.UserRole.COMPLIANCE, msg, txn.getTxnId());
//        }
//    }
//
//    private void notifyByRole(User.UserRole role, String msg, Long txnId) {
//        try {
//            List<User> users = userRepo.findByRoleAndDeletedFalse(role);
//            for (User u : users) {
//                notificationService.send(u.getUserId(), msg,
//                        Notification.NotificationCategory.POLICY, txnId, "TRANSACTION");
//            }
//        } catch (Exception e) {
//            log.warn("Notify {} failed: {}", role, e.getMessage());
//        }
//    }
//}

package com.corpcards.modules.compliance.service;

import com.corpcards.modules.compliance.entity.PolicyRule;
import com.corpcards.modules.compliance.repository.PolicyRuleRepository;
import com.corpcards.modules.expenses.entity.ExpenseLine;
import com.corpcards.modules.expenses.entity.ExpenseReport;
import com.corpcards.modules.expenses.repository.ExpenseLineRepository;
import com.corpcards.modules.expenses.repository.ExpenseReportRepository;
import com.corpcards.modules.notifications.entity.Notification;
import com.corpcards.modules.notifications.service.NotificationService;
import com.corpcards.modules.transactions.entity.CardTransaction;
import com.corpcards.modules.transactions.repository.CardTransactionRepository;
import com.corpcards.modules.identity.entity.User;
import com.corpcards.modules.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PolicyCheckService {

    private final PolicyRuleRepository policyRuleRepo;
    private final BreachService breachService;
    private final NotificationService notificationService;
    private final UserRepository userRepo;
    private final CardTransactionRepository txnRepo;
    private final ExpenseLineRepository expenseLineRepo;
    private final ExpenseReportRepository expenseReportRepo;

    /**
     * Called after every new card transaction.
     * Category-based rules will not fire here (transactions have no expense category);
     * only amount-only rules apply at this stage.
     */
    @Transactional
    public void checkTransaction(CardTransaction txn) {
        try {
            Long programId = txn.getCardAccount().getProgram().getProgramId();
            if (programId == null) return;
            List<PolicyRule> rules = policyRuleRepo
                    .findByProgram_ProgramIdAndStatusAndDeletedFalse(programId, PolicyRule.RuleStatus.ACTIVE);
            for (PolicyRule rule : rules) {
                // Pass empty string for category — card transactions have no expense category
                if (evaluateRule(rule.getRuleExpression(), txn.getAmount(), "")) {
                    if (!breachService.breachExists(txn.getTxnId(), rule.getRuleId())) {
                        String notes = buildNotes(txn, rule);
                        breachService.createTransactionBreach(txn.getTxnId(), rule, notes);
                        notifyBreach(txn, rule, notes);
                        log.info("Breach created: txn={}, rule={}, sev={}",
                                txn.getTxnId(), rule.getRuleName(), rule.getSeverity());
                    }
                }
            }
        } catch (Exception e) {
            log.error("Policy check failed txn {}: {}", txn.getTxnId(), e.getMessage(), e);
        }
    }

    /**
     * Scans ALL existing card transactions AND submitted expense report lines.
     * Called from the admin Breaches page scan button.
     */
    @Transactional
    public int scanAllTransactions() {
        int count = 0;

        // --- Scan card transactions (amount-only rules) ---
        for (CardTransaction txn : txnRepo.findAll()) {
            try {
                Long programId = txn.getCardAccount().getProgram().getProgramId();
                if (programId == null) continue;
                List<PolicyRule> rules = policyRuleRepo
                        .findByProgram_ProgramIdAndStatusAndDeletedFalse(programId, PolicyRule.RuleStatus.ACTIVE);
                for (PolicyRule rule : rules) {
                    if (evaluateRule(rule.getRuleExpression(), txn.getAmount(), "")) {
                        if (!breachService.breachExists(txn.getTxnId(), rule.getRuleId())) {
                            String notes = buildNotes(txn, rule);
                            breachService.createTransactionBreach(txn.getTxnId(), rule, notes);
                            notifyBreach(txn, rule, notes);
                            count++;
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Scan failed txn {}: {}", txn.getTxnId(), e.getMessage());
            }
        }

        // --- Scan expense report lines (category-aware rules) ---
        List<PolicyRule> allActiveRules = policyRuleRepo.findByStatusAndDeletedFalse(PolicyRule.RuleStatus.ACTIVE);
        for (ExpenseReport report : expenseReportRepo.findByStatus(ExpenseReport.ReportStatus.SUBMITTED)) {
            for (ExpenseLine line : expenseLineRepo.findByExpenseReport_ReportIdAndDeletedFalse(report.getReportId())) {
                List<PolicyRule> rules = allActiveRules;
                if (line.getTransaction() != null) {
                    try {
                        Long programId = line.getTransaction().getCardAccount().getProgram().getProgramId();
                        rules = policyRuleRepo.findByProgram_ProgramIdAndStatusAndDeletedFalse(
                                programId, PolicyRule.RuleStatus.ACTIVE);
                    } catch (Exception ignored) {}
                }
                // Resolve the category name for this expense line
                String lineCategory = line.getCategory() != null ? line.getCategory().name() : "";
                for (PolicyRule rule : rules) {
                    try {
                        if (evaluateRule(rule.getRuleExpression(), line.getAmount(), lineCategory)) {
                            if (!breachService.reportBreachExists(report.getReportId(), rule.getRuleId())) {
                                String notes = String.format(
                                        "Expense line ₹%s (%s) in report #%d violated rule '%s'",
                                        line.getAmount().toPlainString(),
                                        lineCategory,
                                        report.getReportId(),
                                        rule.getRuleName());
                                breachService.createReportBreach(report, rule, notes);
                                count++;
                            }
                        }
                    } catch (Exception e) {
                        log.error("Scan failed expense line {}: {}", line.getExpenseLineId(), e.getMessage());
                    }
                }
            }
        }

        log.info("Scan complete: {} breaches created", count);
        return count;
    }

    // ── Rule Evaluation ─────────────────────────────────────────────────────────

    /**
     * Evaluates a rule expression against a transaction amount and optional category.
     *
     * Supported expression forms:
     *   amount > 5000
     *   amount >= 5000
     *   category == MEAL AND amount > 2000
     *
     * When category is blank (""), category-prefixed rules will never match,
     * which is the correct behaviour for raw card transactions.
     */
    private boolean evaluateRule(String expression, BigDecimal amount, String category) {
        try {
            String expr = expression.trim();
            if (expr.toUpperCase().contains(" AND ")) {
                String[] parts = expr.split("(?i)\\s+AND\\s+", 2);
                return evaluateCategoryClause(parts[0].trim(), category)
                        && evaluateAmountClause(parts[1].trim(), amount);
            }
            return evaluateAmountClause(expr, amount);
        } catch (Exception e) {
            log.warn("Rule eval failed '{}': {}", expression, e.getMessage());
            return false;
        }
    }

    /**
     * Evaluates the category half of a compound expression.
     * Expected form: {@code category == MEAL}
     */
    private boolean evaluateCategoryClause(String clause, String category) {
        if (category == null || category.isBlank()) return false;
        String[] parts = clause.trim().split("\\s+");
        if (parts.length == 3
                && parts[0].equalsIgnoreCase("category")
                && parts[1].equals("==")) {
            return parts[2].equalsIgnoreCase(category);
        }
        return false;
    }

    /**
     * Evaluates the amount half of an expression.
     * Expected form: {@code amount > 5000}
     */
    private boolean evaluateAmountClause(String clause, BigDecimal amount) {
        String[] parts = normalizeExpression(clause);
        if (parts.length == 3 && parts[0].equalsIgnoreCase("amount")) {
            BigDecimal val = new BigDecimal(parts[2]);
            return switch (parts[1]) {
                case ">"  -> amount.compareTo(val) > 0;
                case ">=" -> amount.compareTo(val) >= 0;
                case "<"  -> amount.compareTo(val) < 0;
                case "<=" -> amount.compareTo(val) <= 0;
                case "==" -> amount.compareTo(val) == 0;
                case "!=" -> amount.compareTo(val) != 0;
                default   -> false;
            };
        }
        return false;
    }

    /**
     * Normalises an expression like "amount>5000" or "amount >= 5000"
     * into the token array ["amount", ">=", "5000"].
     */
    private String[] normalizeExpression(String expression) {
        String e = expression.trim()
                .replaceAll("\\s*>=\\s*", " >= ")
                .replaceAll("\\s*<=\\s*", " <= ")
                .replaceAll("\\s*!=\\s*", " != ")
                .replaceAll("\\s*==\\s*", " == ")
                .replaceAll("\\s*>\\s*(?!=)", " > ")
                .replaceAll("\\s*<\\s*(?!=)", " < ")
                .replaceAll("\\s+", " ").trim();
        return e.split(" ");
    }

    // ── Notification Helpers ─────────────────────────────────────────────────────

    private String buildNotes(CardTransaction txn, PolicyRule rule) {
        return String.format("Transaction #%d (₹%s at %s) violated rule '%s'",
                txn.getTxnId(), txn.getAmount().toPlainString(),
                txn.getMerchantName(), rule.getRuleName());
    }

    private void notifyBreach(CardTransaction txn, PolicyRule rule, String notes) {
        String msg = "⚠️ Policy Breach: " + notes + " [" + rule.getSeverity().name() + "]";

        // Always notify the card holder
        notificationService.send(txn.getCardAccount().getHolderUserId(), msg,
                Notification.NotificationCategory.POLICY, txn.getTxnId(), "TRANSACTION");

        // Always notify Admin
        notifyByRole(User.UserRole.ADMIN, msg, txn.getTxnId());

        // FLAG or BLOCK → notify Manager
        if (rule.getSeverity() == PolicyRule.RuleSeverity.FLAG ||
                rule.getSeverity() == PolicyRule.RuleSeverity.BLOCK) {
            notifyByRole(User.UserRole.MANAGER, msg, txn.getTxnId());
        }

        // BLOCK only → notify Compliance
        if (rule.getSeverity() == PolicyRule.RuleSeverity.BLOCK) {
            notifyByRole(User.UserRole.COMPLIANCE, msg, txn.getTxnId());
        }
    }

    private void notifyByRole(User.UserRole role, String msg, Long txnId) {
        try {
            List<User> users = userRepo.findByRoleAndDeletedFalse(role);
            for (User u : users) {
                notificationService.send(u.getUserId(), msg,
                        Notification.NotificationCategory.POLICY, txnId, "TRANSACTION");
            }
        } catch (Exception e) {
            log.warn("Notify {} failed: {}", role, e.getMessage());
        }
    }
}
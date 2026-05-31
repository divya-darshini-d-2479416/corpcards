package com.corpcards.modules.compliance;

import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.compliance.dto.ComplianceDtos;
import com.corpcards.modules.compliance.entity.Breach;
import com.corpcards.modules.compliance.entity.PolicyRule;
import com.corpcards.modules.compliance.repository.BreachRepository;
import com.corpcards.modules.compliance.repository.PolicyRuleRepository;
import com.corpcards.modules.compliance.service.ComplianceService;
import com.corpcards.modules.expenses.entity.ExpenseReport;
import com.corpcards.modules.identity.service.AuditService;
import com.corpcards.modules.organizations.entity.Organization;
import com.corpcards.modules.organizations.entity.Program;
import com.corpcards.modules.organizations.repository.ProgramRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ComplianceService Unit Tests")
class ComplianceServiceTest {

    @Mock private PolicyRuleRepository ruleRepo;
    @Mock private BreachRepository breachRepo;
    @Mock private ProgramRepository programRepo;
    @Mock private AuditService auditService;

    @InjectMocks private ComplianceService complianceService;

    private Program program;
    private PolicyRule rule;
    private Breach openBreach;

    @BeforeEach
    void setUp() {
        Organization org = Organization.builder().orgId(1L).legalName("ACME Corp").build();
        program = Program.builder().programId(1L).organization(org).programName("TP").build();
        rule = PolicyRule.builder().ruleId(1L).program(program)
                .ruleName("MEAL_LIMIT").ruleExpression("amount > 100")
                .severity(PolicyRule.RuleSeverity.FLAG).status(PolicyRule.RuleStatus.ACTIVE).build();

        ExpenseReport report = ExpenseReport.builder().reportId(1L).userId(5L).build();
        openBreach = Breach.builder().breachId(1L).expenseReport(report)
                .policyRule(rule).severity(PolicyRule.RuleSeverity.FLAG).build();
    }

    @Test
    @DisplayName("should create a policy rule")
    void createRule_success() {
        ComplianceDtos.CreatePolicyRuleRequest req = new ComplianceDtos.CreatePolicyRuleRequest();
        req.setRuleName("MEAL_LIMIT"); req.setRuleExpression("amount > 100");
        req.setSeverity(PolicyRule.RuleSeverity.FLAG);

        when(programRepo.findById(1L)).thenReturn(Optional.of(program));
        when(ruleRepo.save(any())).thenReturn(rule);

        ComplianceDtos.PolicyRuleResponse result = complianceService.createRule(1L, req);
        assertThat(result.getRuleName()).isEqualTo("MEAL_LIMIT");
        assertThat(result.getSeverity()).isEqualTo("FLAG");
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when program not found for rule creation")
    void createRule_programNotFound_throws() {
        ComplianceDtos.CreatePolicyRuleRequest req = new ComplianceDtos.CreatePolicyRuleRequest();
        req.setRuleName("X"); req.setRuleExpression("y > 0");
        req.setSeverity(PolicyRule.RuleSeverity.INFO);

        when(programRepo.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> complianceService.createRule(999L, req))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("should dispose breach as WAIVED")
    void disposeBreach_success() {
        ComplianceDtos.DisposeBreachRequest req = new ComplianceDtos.DisposeBreachRequest();
        req.setDisposition(Breach.BreachDisposition.WAIVED);
        req.setNotes("One-time exception approved by VP");

        when(breachRepo.findById(1L)).thenReturn(Optional.of(openBreach));
        when(breachRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ComplianceDtos.BreachResponse result = complianceService.disposeBreach(1L, req, 3L);
        assertThat(result.getDisposition()).isEqualTo("WAIVED");
        assertThat(result.getNotes()).isEqualTo("One-time exception approved by VP");
        assertThat(result.getDisposedBy()).isEqualTo(3L);
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when breach not found")
    void disposeBreach_notFound_throws() {
        ComplianceDtos.DisposeBreachRequest req = new ComplianceDtos.DisposeBreachRequest();
        req.setDisposition(Breach.BreachDisposition.JUSTIFIED);

        when(breachRepo.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> complianceService.disposeBreach(999L, req, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

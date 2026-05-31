//package com.corpcards.modules.compliance.service;
//
//import com.corpcards.common.exception.ResourceNotFoundException;
//import com.corpcards.modules.compliance.dto.ComplianceDtos;
//import com.corpcards.modules.compliance.entity.Breach;
//import com.corpcards.modules.compliance.entity.PolicyRule;
//import com.corpcards.modules.compliance.repository.BreachRepository;
//import com.corpcards.modules.compliance.repository.PolicyRuleRepository;
//import com.corpcards.modules.identity.service.AuditService;
//import com.corpcards.modules.organizations.repository.ProgramRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class ComplianceService {
//
//    private final PolicyRuleRepository ruleRepo;
//    private final BreachRepository breachRepo;
//    private final ProgramRepository programRepo;
//    private final AuditService auditService;
//
//    @Transactional
//    public ComplianceDtos.PolicyRuleResponse createRule(Long programId, ComplianceDtos.CreatePolicyRuleRequest req) {
//        var program = programRepo.findById(programId)
//                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", programId));
//        PolicyRule rule = PolicyRule.builder()
//                .program(program).ruleName(req.getRuleName())
//                .ruleExpression(req.getRuleExpression()).severity(req.getSeverity()).build();
//        return toRuleResponse(ruleRepo.save(rule));
//    }
//
//    @Transactional(readOnly = true)
//    public List<ComplianceDtos.PolicyRuleResponse> getRulesByProgram(Long programId) {
//        return ruleRepo.findByProgram_ProgramIdAndDeletedFalse(programId)
//                .stream().map(this::toRuleResponse).collect(Collectors.toList());
//    }
//
//    @Transactional(readOnly = true)
//    public Page<ComplianceDtos.BreachResponse> getUndisposedBreaches(Pageable pageable) {
//        return breachRepo.findByDispositionIsNullAndDeletedFalse(pageable).map(this::toBreachResponse);
//    }
//
//    @Transactional(readOnly = true)
//    public Page<ComplianceDtos.BreachResponse> getBreachesByReport(Long reportId, Pageable pageable) {
//        return breachRepo.findByExpenseReport_ReportIdAndDeletedFalse(reportId, pageable).map(this::toBreachResponse);
//    }
//
//    @Transactional
//    public ComplianceDtos.BreachResponse disposeBreach(Long breachId, ComplianceDtos.DisposeBreachRequest req, Long userId) {
//        Breach breach = breachRepo.findById(breachId)
//                .orElseThrow(() -> new ResourceNotFoundException("Breach", "id", breachId));
//        breach.setDisposition(req.getDisposition());
//        breach.setNotes(req.getNotes());
//        breach.setDisposedBy(userId);
//        breach.setDisposedDate(LocalDateTime.now());
//        breach = breachRepo.save(breach);
//        auditService.log(userId, "BREACH_DISPOSED", "Breach:" + breachId, req.getDisposition().name());
//        return toBreachResponse(breach);
//    }
//
//    private ComplianceDtos.PolicyRuleResponse toRuleResponse(PolicyRule r) {
//        ComplianceDtos.PolicyRuleResponse d = new ComplianceDtos.PolicyRuleResponse();
//        d.setRuleId(r.getRuleId()); d.setProgramId(r.getProgram().getProgramId());
//        d.setRuleName(r.getRuleName()); d.setRuleExpression(r.getRuleExpression());
//        d.setSeverity(r.getSeverity().name()); d.setStatus(r.getStatus().name());
//        d.setCreatedAt(r.getCreatedAt() != null ? r.getCreatedAt().toString() : null); return d;
//    }
//
//    private ComplianceDtos.BreachResponse toBreachResponse(Breach b) {
//        ComplianceDtos.BreachResponse d = new ComplianceDtos.BreachResponse();
//        d.setBreachId(b.getBreachId()); d.setReportId(b.getExpenseReport().getReportId());
//        d.setRuleId(b.getPolicyRule().getRuleId()); d.setRuleName(b.getPolicyRule().getRuleName());
//        d.setSeverity(b.getSeverity().name()); d.setNotes(b.getNotes());
//        d.setDisposition(b.getDisposition() != null ? b.getDisposition().name() : null);
//        d.setDisposedBy(b.getDisposedBy());
//        d.setDisposedDate(b.getDisposedDate() != null ? b.getDisposedDate().toString() : null);
//        d.setCreatedAt(b.getCreatedAt() != null ? b.getCreatedAt().toString() : null); return d;
//    }
//}

package com.corpcards.modules.compliance.service;

import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.compliance.dto.ComplianceDtos;
import com.corpcards.modules.compliance.entity.Breach;
import com.corpcards.modules.compliance.entity.PolicyRule;
import com.corpcards.modules.compliance.repository.BreachRepository;
import com.corpcards.modules.compliance.repository.PolicyRuleRepository;
import com.corpcards.modules.identity.service.AuditService;
import com.corpcards.modules.organizations.repository.ProgramRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceService {

    private final PolicyRuleRepository ruleRepo;
    private final BreachRepository breachRepo;
    private final ProgramRepository programRepo;
    private final AuditService auditService;

    @Transactional
    public ComplianceDtos.PolicyRuleResponse createRule(Long programId, ComplianceDtos.CreatePolicyRuleRequest req) {
        var program = programRepo.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", programId));
        PolicyRule rule = PolicyRule.builder()
                .program(program)
                .ruleName(req.getRuleName())
                .ruleExpression(req.getRuleExpression())
                .severity(req.getSeverity())
                .build();
        return toRuleResponse(ruleRepo.save(rule));
    }

    @Transactional(readOnly = true)
    public List<ComplianceDtos.PolicyRuleResponse> getRulesByProgram(Long programId) {
        return ruleRepo.findByProgram_ProgramIdAndDeletedFalse(programId)
                .stream().map(this::toRuleResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<ComplianceDtos.BreachResponse> getUndisposedBreaches(Pageable pageable) {
        return breachRepo.findByDispositionIsNullAndDeletedFalse(pageable).map(this::toBreachResponse);
    }

    @Transactional(readOnly = true)
    public Page<ComplianceDtos.BreachResponse> getBreachesByReport(Long reportId, Pageable pageable) {
        return breachRepo.findByExpenseReport_ReportIdAndDeletedFalse(reportId, pageable).map(this::toBreachResponse);
    }

    @Transactional
    public ComplianceDtos.BreachResponse disposeBreach(Long breachId, ComplianceDtos.DisposeBreachRequest req, Long userId) {
        Breach breach = breachRepo.findById(breachId)
                .orElseThrow(() -> new ResourceNotFoundException("Breach", "id", breachId));
        breach.setDisposition(req.getDisposition());
        breach.setNotes(req.getNotes());
        breach.setDisposedBy(userId);
        breach.setDisposedDate(LocalDateTime.now());
        breach = breachRepo.save(breach);
        auditService.log(userId, "BREACH_DISPOSED", "Breach:" + breachId, req.getDisposition().name());
        return toBreachResponse(breach);
    }

    private ComplianceDtos.PolicyRuleResponse toRuleResponse(PolicyRule r) {
        ComplianceDtos.PolicyRuleResponse d = new ComplianceDtos.PolicyRuleResponse();
        d.setRuleId(r.getRuleId());
        d.setProgramId(r.getProgram().getProgramId());
        d.setRuleName(r.getRuleName());
        d.setRuleExpression(r.getRuleExpression());
        d.setSeverity(r.getSeverity().name());
        d.setStatus(r.getStatus().name());
        d.setCreatedAt(r.getCreatedAt() != null ? r.getCreatedAt().toString() : null);
        return d;
    }

    private ComplianceDtos.BreachResponse toBreachResponse(Breach b) {
        ComplianceDtos.BreachResponse d = new ComplianceDtos.BreachResponse();
        d.setBreachId(b.getBreachId());
        // FIX: null-safe — transaction breaches have no expenseReport
        d.setReportId(b.getExpenseReport() != null ? b.getExpenseReport().getReportId() : null);
        d.setRuleId(b.getPolicyRule() != null ? b.getPolicyRule().getRuleId() : null);
        d.setRuleName(b.getPolicyRule() != null ? b.getPolicyRule().getRuleName() : null);
        d.setSeverity(b.getSeverity() != null ? b.getSeverity().name() : null);
        d.setNotes(b.getNotes());
        d.setDisposition(b.getDisposition() != null ? b.getDisposition().name() : null);
        d.setDisposedBy(b.getDisposedBy());
        d.setDisposedDate(b.getDisposedDate() != null ? b.getDisposedDate().toString() : null);
        d.setCreatedAt(b.getCreatedAt() != null ? b.getCreatedAt().toString() : null);
        return d;
    }
}
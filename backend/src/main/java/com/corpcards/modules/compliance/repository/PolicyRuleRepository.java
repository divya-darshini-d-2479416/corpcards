package com.corpcards.modules.compliance.repository;

import com.corpcards.modules.compliance.entity.PolicyRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicyRuleRepository extends JpaRepository<PolicyRule, Long> {
    List<PolicyRule> findByProgram_ProgramIdAndDeletedFalse(Long programId);
    List<PolicyRule> findByProgram_ProgramIdAndStatusAndDeletedFalse(Long programId, PolicyRule.RuleStatus status);
    List<PolicyRule> findByStatusAndDeletedFalse(PolicyRule.RuleStatus status);
}

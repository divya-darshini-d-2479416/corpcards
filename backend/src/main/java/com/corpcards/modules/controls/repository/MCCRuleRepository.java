package com.corpcards.modules.controls.repository;

import com.corpcards.modules.controls.entity.MCCRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MCCRuleRepository extends JpaRepository<MCCRule, Long> {
    List<MCCRule> findByProgram_ProgramIdAndDeletedFalse(Long programId);
    List<MCCRule> findByProgram_ProgramIdAndStatusAndDeletedFalse(Long programId, MCCRule.MCCStatus status);
}

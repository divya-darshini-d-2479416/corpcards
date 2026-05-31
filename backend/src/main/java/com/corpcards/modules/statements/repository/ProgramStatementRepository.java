package com.corpcards.modules.statements.repository;

import com.corpcards.modules.statements.entity.ProgramStatement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProgramStatementRepository extends JpaRepository<ProgramStatement, Long> {
    Page<ProgramStatement> findByProgram_ProgramIdAndDeletedFalse(Long programId, Pageable pageable);
}

package com.corpcards.modules.analytics.repository;

import com.corpcards.modules.analytics.entity.ProgramReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProgramReportRepository extends JpaRepository<ProgramReport, Long> {
    Page<ProgramReport> findByOrgIdAndDeletedFalse(Long orgId, Pageable pageable);
    Page<ProgramReport> findByProgramIdAndDeletedFalse(Long programId, Pageable pageable);
}

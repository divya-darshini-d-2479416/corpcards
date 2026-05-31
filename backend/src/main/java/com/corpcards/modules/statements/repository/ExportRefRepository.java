package com.corpcards.modules.statements.repository;

import com.corpcards.modules.statements.entity.ExportRef;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExportRefRepository extends JpaRepository<ExportRef, Long> {
    Page<ExportRef> findByReportIdAndDeletedFalse(Long reportId, Pageable pageable);
    Page<ExportRef> findByDeletedFalse(Pageable pageable);
}

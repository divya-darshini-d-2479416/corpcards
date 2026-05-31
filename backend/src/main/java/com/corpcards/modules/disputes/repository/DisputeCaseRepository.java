package com.corpcards.modules.disputes.repository;

import com.corpcards.modules.disputes.entity.DisputeCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DisputeCaseRepository extends JpaRepository<DisputeCase, Long> {
    Page<DisputeCase> findByStatusAndDeletedFalse(DisputeCase.DisputeStatus status, Pageable pageable);
    Page<DisputeCase> findByDeletedFalse(Pageable pageable);
    Page<DisputeCase> findByTransaction_CardAccount_HolderUserIdAndDeletedFalse(Long userId, Pageable pageable);
}

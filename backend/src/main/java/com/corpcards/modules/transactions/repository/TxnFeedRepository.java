package com.corpcards.modules.transactions.repository;

import com.corpcards.modules.transactions.entity.TxnFeed;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TxnFeedRepository extends JpaRepository<TxnFeed, Long> {
    Page<TxnFeed> findByProgram_ProgramIdAndDeletedFalse(Long programId, Pageable pageable);
}

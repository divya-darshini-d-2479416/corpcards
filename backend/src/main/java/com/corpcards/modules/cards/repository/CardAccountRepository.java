package com.corpcards.modules.cards.repository;

import com.corpcards.modules.cards.entity.CardAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardAccountRepository extends JpaRepository<CardAccount, Long> {
    Page<CardAccount> findByHolderUserIdAndDeletedFalse(Long userId, Pageable pageable);
    Page<CardAccount> findByProgram_ProgramIdAndDeletedFalse(Long programId, Pageable pageable);
    Optional<CardAccount> findByCardRefAndDeletedFalse(String cardRef);
    List<CardAccount> findByStatusAndDeletedFalse(CardAccount.CardStatus status);

    @Query("SELECT COUNT(c) FROM CardAccount c WHERE c.program.programId = :programId AND c.deleted = false AND c.status = 'ACTIVE'")
    long countActiveByProgram(Long programId);

    @Query("SELECT COALESCE(SUM(c.creditLimit), 0) FROM CardAccount c WHERE c.program.programId = :programId AND c.deleted = false AND c.status = 'ACTIVE'")
    java.math.BigDecimal sumCreditLimitByProgram(Long programId);

    @Query("SELECT COALESCE(SUM(c.availableLimit), 0) FROM CardAccount c WHERE c.program.programId = :programId AND c.deleted = false AND c.status = 'ACTIVE'")
    java.math.BigDecimal sumAvailableLimitByProgram(Long programId);
}

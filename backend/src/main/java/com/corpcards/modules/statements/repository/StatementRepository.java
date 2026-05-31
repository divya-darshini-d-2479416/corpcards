package com.corpcards.modules.statements.repository;

import com.corpcards.modules.statements.entity.Statement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatementRepository extends JpaRepository<Statement, Long> {
    Page<Statement> findByCardAccount_CardAccountIdAndDeletedFalse(Long cardAccountId, Pageable pageable);
}

package com.corpcards.modules.transactions.repository;

import com.corpcards.modules.transactions.entity.CardTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {
    Page<CardTransaction> findByCardAccount_CardAccountIdAndDeletedFalse(Long cardAccountId, Pageable pageable);
    Page<CardTransaction> findByCardAccount_CardAccountIdAndTxnDateBetweenAndDeletedFalse(Long cardAccountId, LocalDate from, LocalDate to, Pageable pageable);

    @Query("SELECT COALESCE(SUM(t.amount),0) FROM CardTransaction t WHERE t.cardAccount.cardAccountId = :cardAccountId AND t.txnDate = :date AND t.deleted = false AND t.status = 'POSTED'")
    BigDecimal sumDailySpend(Long cardAccountId, LocalDate date);

    @Query("SELECT COALESCE(SUM(t.amount),0) FROM CardTransaction t WHERE t.cardAccount.cardAccountId = :cardAccountId AND YEAR(t.txnDate) = :year AND MONTH(t.txnDate) = :month AND t.deleted = false AND t.status = 'POSTED'")
    BigDecimal sumMonthlySpend(Long cardAccountId, int year, int month);

    @Query("SELECT t.mcc, COUNT(t), SUM(t.amount) FROM CardTransaction t WHERE t.cardAccount.program.programId = :programId AND t.deleted = false GROUP BY t.mcc ORDER BY SUM(t.amount) DESC")
    List<Object[]> topMccByProgram(Long programId);

    @Query("SELECT COUNT(t) FROM CardTransaction t WHERE t.cardAccount.program.programId = :programId AND t.deleted = false")
    long countByProgram(Long programId);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM CardTransaction t WHERE t.cardAccount.program.programId = :programId AND t.deleted = false AND t.status = 'POSTED'")
    BigDecimal sumAmountByProgram(Long programId);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM CardTransaction t WHERE t.cardAccount.cardAccountId = :cardAccountId AND t.txnDate BETWEEN :from AND :to AND t.deleted = false AND t.status = 'POSTED'")
    BigDecimal sumByCardAndPeriod(Long cardAccountId, LocalDate from, LocalDate to);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM CardTransaction t WHERE t.cardAccount.program.programId = :programId AND t.txnDate BETWEEN :from AND :to AND t.deleted = false AND t.status = 'POSTED'")
    BigDecimal sumByProgramAndPeriod(Long programId, LocalDate from, LocalDate to);

    @Query("SELECT t.cardAccount.cardAccountId FROM CardTransaction t WHERE t.txnId = :txnId")
    Long findCardAccountIdByTxnId(Long txnId);
}

package com.corpcards.modules.statements.service;

import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.cards.repository.CardAccountRepository;
import com.corpcards.modules.organizations.repository.ProgramRepository;
import com.corpcards.modules.statements.entity.*;
import com.corpcards.modules.statements.repository.*;
import com.corpcards.modules.transactions.repository.CardTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatementService {

    private final StatementRepository stmtRepo;
    private final ProgramStatementRepository progStmtRepo;
    private final ExportRefRepository exportRepo;
    private final CardAccountRepository cardAccountRepo;
    private final ProgramRepository programRepo;
    private final CardTransactionRepository txnRepo;

    private static final BigDecimal MIN_DUE_RATE = new BigDecimal("0.10");

    // --- Card Statements ---
    @Transactional
    public Statement generateCardStatement(Long cardAccountId, LocalDate from, LocalDate to) {
        var account = cardAccountRepo.findById(cardAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("CardAccount", "id", cardAccountId));
        BigDecimal closing = txnRepo.sumByCardAndPeriod(cardAccountId, from, to);
        BigDecimal minDue  = closing.multiply(MIN_DUE_RATE).setScale(2, RoundingMode.HALF_UP);
        Statement stmt = Statement.builder()
                .cardAccount(account).periodStart(from).periodEnd(to)
                .closingBalance(closing).minDue(minDue)
                .status(Statement.StatementStatus.OPEN).build();
        return stmtRepo.save(stmt);
    }

    @Transactional(readOnly = true)
    public Page<Statement> getCardStatements(Long cardAccountId, Pageable pageable) {
        return stmtRepo.findByCardAccount_CardAccountIdAndDeletedFalse(cardAccountId, pageable);
    }

    // --- Program Statements ---
    @Transactional
    public ProgramStatement generateProgramStatement(Long programId, LocalDate from, LocalDate to) {
        var program = programRepo.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", programId));
        BigDecimal totalDue = txnRepo.sumByProgramAndPeriod(programId, from, to);
        ProgramStatement ps = ProgramStatement.builder()
                .program(program).periodStart(from).periodEnd(to)
                .totalDue(totalDue).status(ProgramStatement.ProgStmtStatus.OPEN).build();
        return progStmtRepo.save(ps);
    }

    @Transactional(readOnly = true)
    public Page<ProgramStatement> getProgramStatements(Long programId, Pageable pageable) {
        return progStmtRepo.findByProgram_ProgramIdAndDeletedFalse(programId, pageable);
    }

    // --- Exports ---
    @Transactional
    public ExportRef createExport(Long reportId, ExportRef.ExportType type) {
        ExportRef export = ExportRef.builder()
                .reportId(reportId).exportType(type)
                .payloadUri("/exports/" + type.name().toLowerCase() + "/" + reportId + ".json")
                .status(ExportRef.ExportStatus.GENERATED).build();
        return exportRepo.save(export);
    }

    @Transactional(readOnly = true)
    public Page<ExportRef> getAllExports(Pageable pageable) {
        return exportRepo.findByDeletedFalse(pageable);
    }
}

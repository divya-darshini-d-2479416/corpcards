package com.corpcards.modules.transactions.repository;

import com.corpcards.modules.transactions.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    Optional<Receipt> findByTransaction_TxnIdAndDeletedFalse(Long txnId);
    Optional<Receipt> findFirstByTransaction_TxnId(Long txnId);
    List<Receipt> findByUploadedByAndDeletedFalse(Long userId);
}
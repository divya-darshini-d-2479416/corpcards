package com.corpcards.modules.transactions.service;

import com.corpcards.common.exception.BusinessException;
import com.corpcards.common.exception.ResourceNotFoundException;
import com.corpcards.modules.cards.entity.CardAccount;
import com.corpcards.modules.cards.repository.CardAccountRepository;
import com.corpcards.modules.transactions.dto.TransactionDtos;
import com.corpcards.modules.transactions.entity.*;
import com.corpcards.modules.transactions.repository.*;
import com.corpcards.modules.compliance.service.PolicyCheckService;
import com.corpcards.modules.organizations.repository.ProgramRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "application/pdf");
    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024; //10MB

    private final CardTransactionRepository txnRepo;
    private final TxnFeedRepository feedRepo;
    private final ReceiptRepository receiptRepo;
    private final CardAccountRepository cardAccountRepo;
    private final ProgramRepository programRepo;
    private final PolicyCheckService policyCheckService;

    @Value("${corpcards.uploads.dir:./uploads}")
    private String uploadsDir;

    public record ReceiptFile(Resource resource, String filename, String contentType) {}

    @Transactional //everything inside this method runs in one database transaction
    public TransactionDtos.TransactionResponse simulate(TransactionDtos.SimulateTransactionRequest req, Long userId) {
        CardAccount account = cardAccountRepo.findById(req.getCardAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("CardAccount", "id", req.getCardAccountId()));
        if (account.getStatus() != CardAccount.CardStatus.ACTIVE) {
            throw new BusinessException("Card is not active. Current status: " + account.getStatus());
        }
        if (req.getAmount().compareTo(account.getAvailableLimit()) > 0) {
            throw new BusinessException(
                    "Transaction amount ₹" + req.getAmount().toPlainString() +
                    " exceeds available limit ₹" + account.getAvailableLimit().toPlainString());
        }
        CardTransaction txn = CardTransaction.builder()
                .cardAccount(account).txnDate(req.getTxnDate()).postDate(LocalDate.now())
                .amount(req.getAmount()).currency(req.getCurrency())
                .merchantName(req.getMerchantName()).merchantCountry(req.getMerchantCountry())
                .mcc(req.getMcc()).authCode(req.getAuthCode()).build();
        BigDecimal newAvail = account.getAvailableLimit().subtract(req.getAmount());
        account.setAvailableLimit(newAvail);
        cardAccountRepo.save(account);
        CardTransaction savedTxn = txnRepo.save(txn);
        // Check against policy rules asynchronously
        policyCheckService.checkTransaction(savedTxn);
        return toTxnResponse(savedTxn);
    }

    @Transactional(readOnly = true) //transaction won't modify data
    public Page<TransactionDtos.TransactionResponse> getByCard(Long cardAccountId, Pageable pageable) {
        return txnRepo.findByCardAccount_CardAccountIdAndDeletedFalse(cardAccountId, pageable).map(this::toTxnResponse);
    }

    @Transactional(readOnly = true)
    public Page<TransactionDtos.TransactionResponse> getAll(Pageable pageable) {
        return txnRepo.findAll(pageable).map(this::toTxnResponse);
    }

    @Transactional(readOnly = true)
    public TransactionDtos.TransactionResponse getById(Long txnId) {
        return toTxnResponse(txnRepo.findById(txnId)
                .orElseThrow(() -> new ResourceNotFoundException("CardTransaction", "id", txnId)));
    }

    @Transactional
    public TransactionDtos.FeedResponse createFeed(TransactionDtos.CreateFeedRequest req) {
        var program = programRepo.findById(req.getProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", req.getProgramId()));
        TxnFeed feed = TxnFeed.builder().program(program).source(req.getSource()).rowCount(req.getRowCount()).build();
        return toFeedResponse(feedRepo.save(feed));
    }

    @Transactional
    public TransactionDtos.ReceiptResponse attachReceipt(TransactionDtos.AttachReceiptRequest req, Long userId) {
        CardTransaction txn = txnRepo.findById(req.getTxnId())
                .orElseThrow(() -> new ResourceNotFoundException("CardTransaction", "id", req.getTxnId()));
        Receipt receipt = Receipt.builder().transaction(txn).fileUri(req.getFileUri()).uploadedBy(userId).build();
        return toReceiptResponse(receiptRepo.save(receipt));
    }

    @Transactional
    public TransactionDtos.ReceiptResponse uploadReceipt(Long txnId, MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File exceeds 10MB limit");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Only JPG, PNG, and PDF files are allowed");
        }
        CardTransaction txn = txnRepo.findById(txnId)
                .orElseThrow(() -> new ResourceNotFoundException("CardTransaction", "id", txnId));
        try {
            Path receiptsDir = Paths.get(uploadsDir, "receipts").toAbsolutePath().normalize();
            Files.createDirectories(receiptsDir);
            String originalName = file.getOriginalFilename() == null ? "receipt" : file.getOriginalFilename();
            String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
            String storedName = txnId + "_" + System.currentTimeMillis() + "_" + safeName;
            Path target = receiptsDir.resolve(storedName).normalize();
            if (!target.startsWith(receiptsDir)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid filename");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            Receipt receipt = Receipt.builder()
                    .transaction(txn).fileUri(target.toString()).uploadedBy(userId).build();
            return toReceiptResponse(receiptRepo.save(receipt));
        } catch (IOException e) {
            log.error("Failed to store receipt for txn {}", txnId, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store file");
        }
    }

    @Transactional(readOnly = true)
    public ReceiptFile loadReceiptFile(Long receiptId) {
        Receipt receipt = receiptRepo.findById(receiptId)
                .orElseThrow(() -> new ResourceNotFoundException("Receipt", "id", receiptId));
        Path file = Paths.get(receipt.getFileUri()).toAbsolutePath().normalize();
        if (!Files.exists(file) || !Files.isReadable(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Receipt file not found on disk");
        }
        try {
            Resource resource = new UrlResource(file.toUri());
            String ct = Files.probeContentType(file);
            if (ct == null) ct = "application/octet-stream";
            return new ReceiptFile(resource, file.getFileName().toString(), ct);
        } catch (MalformedURLException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Bad file URI");
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read file");
        }
    }

    private TransactionDtos.TransactionResponse toTxnResponse(CardTransaction t) {
        TransactionDtos.TransactionResponse r = new TransactionDtos.TransactionResponse();
        r.setTxnId(t.getTxnId());
        r.setCardAccountId(t.getCardAccount().getCardAccountId());
        r.setTxnDate(t.getTxnDate().toString());
        r.setPostDate(t.getPostDate() != null ? t.getPostDate().toString() : null);
        r.setAmount(t.getAmount());
        r.setCurrency(t.getCurrency());
        r.setMerchantName(t.getMerchantName());
        r.setMerchantCountry(t.getMerchantCountry());
        r.setMcc(t.getMcc());
        r.setAuthCode(t.getAuthCode());
        r.setStatus(t.getStatus().name());
        r.setCreatedAt(t.getCreatedAt() != null ? t.getCreatedAt().toString() : null);
        var receipt = receiptRepo.findFirstByTransaction_TxnId(t.getTxnId());
        r.setReceiptAttached(receipt.isPresent());
        receipt.ifPresent(rec -> r.setReceiptId(rec.getReceiptId()));
        return r;
    }

    private TransactionDtos.FeedResponse toFeedResponse(TxnFeed f) {
        TransactionDtos.FeedResponse r = new TransactionDtos.FeedResponse();
        r.setFeedId(f.getFeedId());
        r.setProgramId(f.getProgram().getProgramId());
        r.setSource(f.getSource());
        r.setReceivedDate(f.getReceivedDate().toString());
        r.setRowCount(f.getRowCount());
        r.setStatus(f.getStatus().name());
        return r;
    }

    private TransactionDtos.ReceiptResponse toReceiptResponse(Receipt r) {
        TransactionDtos.ReceiptResponse d = new TransactionDtos.ReceiptResponse();
        d.setReceiptId(r.getReceiptId());
        d.setTxnId(r.getTransaction().getTxnId());
        d.setFileUri(r.getFileUri());
        d.setUploadedBy(r.getUploadedBy());
        d.setUploadedDate(r.getUploadedDate().toString());
        d.setStatus(r.getStatus().name());
        return d;
    }
}
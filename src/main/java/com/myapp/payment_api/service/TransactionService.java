package com.myapp.payment_api.service;

import com.myapp.payment_api.dto.TransactionRequestDTO;
import com.myapp.payment_api.dto.TransactionResponseDTO;
import com.myapp.payment_api.enums.AccountStatus;
import com.myapp.payment_api.enums.TransactionStatus;
import com.myapp.payment_api.enums.TransactionType;
import com.myapp.payment_api.exception.BadRequestException;
import com.myapp.payment_api.exception.InsufficientFundsException;
import com.myapp.payment_api.exception.ResourceNotFoundException;
import com.myapp.payment_api.model.Account;
import com.myapp.payment_api.model.Transaction;
import com.myapp.payment_api.repository.AccountRepository;
import com.myapp.payment_api.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private static final Logger log =
            LoggerFactory.getLogger(TransactionService.class);
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    // ===== HELPER: Convert Entity to Response DTO =====
    private TransactionResponseDTO toResponseDTO(Transaction transaction) {
        return new TransactionResponseDTO(
                transaction.getId(),
                transaction.getSender() != null
                        ? transaction.getSender().getOwnerName() : null,
                transaction.getReceiver() != null
                        ? transaction.getReceiver().getOwnerName() : null,
                transaction.getAmount(),
                transaction.getDescription(),
                transaction.getType(),
                transaction.getStatus(),
                transaction.getTimestamp()
        );
    }

    // ===== DEPOSIT =====
    @Transactional(rollbackFor = Exception.class)
    public TransactionResponseDTO deposit(Long accountId,
                                          TransactionRequestDTO request) {

        log.info("Deposit started: account={}, amount={}",
                accountId, request.getAmount());

        // Find the account
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> {
                    log.error("Account not found: {}", accountId);
                    return new ResourceNotFoundException(
                            "Account with id " + accountId + " not found");
                });

        // Check account is active
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Account is frozen");
        }

        // Add money to balance
        account.setBalance(account.getBalance() + request.getAmount());
        accountRepository.save(account);

        log.info("Deposit successful: account={}, newBalance={}",
                accountId, account.getBalance());

        // Create transaction record
        Transaction transaction = new Transaction();
        transaction.setReceiver(account);
        transaction.setSender(null);
        transaction.setAmount(request.getAmount());
        transaction.setDescription(request.getDescription());
        transaction.setType(TransactionType.DEPOSIT);
        transaction.setStatus(TransactionStatus.SUCCESS);

        Transaction saved = transactionRepository.save(transaction);
        return toResponseDTO(saved);
    }

    // ===== WITHDRAWAL =====
    @Transactional(rollbackFor = Exception.class)
    public TransactionResponseDTO withdraw(Long accountId,
                                           TransactionRequestDTO request) {

        log.info("Withdrawal started: account={}, amount={}",
                accountId, request.getAmount());

        // Find the account
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> {
                    log.error("Account not found: {}", accountId);
                    return new ResourceNotFoundException(
                            "Account with id " + accountId + " not found");
                });

        // Check account is active
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Account is frozen");
        }

        // Check sufficient funds
        if (account.getBalance() < request.getAmount()) {
            log.error("Insufficient funds: available={}, requested={}",
                    account.getBalance(), request.getAmount());
            throw new InsufficientFundsException(
                    "Insufficient funds. Available: " + account.getBalance()
                            + ", Requested: " + request.getAmount());
        }

        // Deduct money
        account.setBalance(account.getBalance() - request.getAmount());
        accountRepository.save(account);

        log.info("Withdrawal successful: account={}, newBalance={}",
                accountId, account.getBalance());

        // Create transaction record
        Transaction transaction = new Transaction();
        transaction.setSender(account);
        transaction.setReceiver(null);
        transaction.setAmount(request.getAmount());
        transaction.setDescription(request.getDescription());
        transaction.setType(TransactionType.WITHDRAWAL);
        transaction.setStatus(TransactionStatus.SUCCESS);

        Transaction saved = transactionRepository.save(transaction);
        return toResponseDTO(saved);
    }

    // ===== TRANSFER =====
    @Transactional(rollbackFor = Exception.class)
    public TransactionResponseDTO transfer(TransactionRequestDTO request) {

        log.info("Transfer started: sender={}, receiver={}, amount={}",
                request.getSenderId(), request.getReceiverId(),
                request.getAmount());

        // Validate sender and receiver IDs are provided
        if (request.getSenderId() == null) {
            throw new BadRequestException("Sender ID is required for transfers");
        }
        if (request.getReceiverId() == null) {
            throw new BadRequestException("Receiver ID is required for transfers");
        }

        // Cannot send to yourself
        if (request.getSenderId().equals(request.getReceiverId())) {
            throw new BadRequestException("Cannot transfer to yourself");
        }

        // Find sender
        Account sender = accountRepository.findById(request.getSenderId())
                .orElseThrow(() -> {
                    log.error("Sender not found: {}", request.getSenderId());
                    return new ResourceNotFoundException(
                            "Sender account not found");
                });

        // Find receiver
        Account receiver = accountRepository.findById(request.getReceiverId())
                .orElseThrow(() -> {
                    log.error("Receiver not found: {}", request.getReceiverId());
                    return new ResourceNotFoundException(
                            "Receiver account not found");
                });

        // Check sender is active
        if (sender.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Sender account is frozen");
        }

        // Check receiver is active
        if (receiver.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Receiver account is frozen");
        }

        // Check sufficient funds
        if (sender.getBalance() < request.getAmount()) {
            log.error("Insufficient funds: available={}, requested={}",
                    sender.getBalance(), request.getAmount());
            throw new InsufficientFundsException(
                    "Insufficient funds. Available: " + sender.getBalance()
                            + ", Requested: " + request.getAmount());
        }

        // Deduct from sender
        sender.setBalance(sender.getBalance() - request.getAmount());
        accountRepository.save(sender);
        log.info("Deducted {} from sender. New balance: {}",
                request.getAmount(), sender.getBalance());

        // Credit receiver
        receiver.setBalance(receiver.getBalance() + request.getAmount());
        accountRepository.save(receiver);
        log.info("Credited {} to receiver. New balance: {}",
                request.getAmount(), receiver.getBalance());

        // Create transaction record
        Transaction transaction = new Transaction();
        transaction.setSender(sender);
        transaction.setReceiver(receiver);
        transaction.setAmount(request.getAmount());
        transaction.setDescription(request.getDescription());
        transaction.setType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.SUCCESS);

        Transaction saved = transactionRepository.save(transaction);

        log.info("Transfer completed: id={}", saved.getId());

        return toResponseDTO(saved);
    }

    // ===== GET TRANSACTION BY ID =====
    @Transactional(readOnly = true)
    public TransactionResponseDTO getTransactionById(Long id) {

        log.info("Fetching transaction: {}", id);

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Transaction not found: {}", id);
                    return new ResourceNotFoundException(
                            "Transaction with id " + id + " not found");
                });

        return toResponseDTO(transaction);
    }

    // ===== GET ALL TRANSACTIONS (PAGINATED) =====
    @Transactional(readOnly = true)
    public Page<TransactionResponseDTO> getAllTransactions(Pageable pageable) {

        log.info("Fetching all transactions, page: {}",
                pageable.getPageNumber());

        return transactionRepository.findAll(pageable)
                .map(transaction -> toResponseDTO(transaction));
    }

    // ===== GET TRANSACTIONS BY ACCOUNT =====
    @Transactional(readOnly = true)
    public Page<TransactionResponseDTO> getTransactionsByAccount(
            Long accountId, Pageable pageable) {

        log.info("Fetching transactions for account: {}", accountId);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found"));

        return transactionRepository
                .findBySenderOrReceiver(account, account, pageable)
                .map(transaction -> toResponseDTO(transaction));
    }

    // ===== GET TRANSACTIONS BY TYPE =====
    @Transactional(readOnly = true)
    public Page<TransactionResponseDTO> getTransactionsByType(
            TransactionType type, Pageable pageable) {

        log.info("Fetching transactions by type: {}", type);

        return transactionRepository.findByType(type, pageable)
                .map(transaction -> toResponseDTO(transaction));
    }
}
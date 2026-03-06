package com.myapp.payment_api.controller;

import com.myapp.payment_api.dto.TransactionRequestDTO;
import com.myapp.payment_api.dto.TransactionResponseDTO;
import com.myapp.payment_api.enums.TransactionType;
import com.myapp.payment_api.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transactions", description = "Payment and transaction endpoints")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Operation(summary = "Deposit money into an account")
    @ApiResponse(responseCode = "201", description = "Deposit successful")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @PostMapping("/deposit/{accountId}")
    public ResponseEntity<TransactionResponseDTO> deposit(
            @PathVariable Long accountId,
            @Valid @RequestBody TransactionRequestDTO request) {
        return new ResponseEntity<>(
                transactionService.deposit(accountId, request),
                HttpStatus.CREATED);
    }

    @Operation(summary = "Withdraw money from an account")
    @ApiResponse(responseCode = "201", description = "Withdrawal successful")
    @ApiResponse(responseCode = "400", description = "Insufficient funds or account frozen")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @PostMapping("/withdraw/{accountId}")
    public ResponseEntity<TransactionResponseDTO> withdraw(
            @PathVariable Long accountId,
            @Valid @RequestBody TransactionRequestDTO request) {
        return new ResponseEntity<>(
                transactionService.withdraw(accountId, request),
                HttpStatus.CREATED);
    }

    @Operation(summary = "Transfer money between accounts")
    @ApiResponse(responseCode = "201", description = "Transfer successful")
    @ApiResponse(responseCode = "400", description = "Insufficient funds, frozen account, or self-transfer")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponseDTO> transfer(
            @Valid @RequestBody TransactionRequestDTO request) {
        return new ResponseEntity<>(
                transactionService.transfer(request),
                HttpStatus.CREATED);
    }

    @Operation(summary = "Get transaction by ID")
    @ApiResponse(responseCode = "200", description = "Transaction found")
    @ApiResponse(responseCode = "404", description = "Transaction not found")
    @GetMapping("/{id}")
    public TransactionResponseDTO getTransactionById(@PathVariable Long id) {
        return transactionService.getTransactionById(id);
    }

    @Operation(summary = "Get all transactions (paginated)")
    @GetMapping
    public Page<TransactionResponseDTO> getAllTransactions(
            @PageableDefault(size = 10, sort = "timestamp")
            Pageable pageable) {
        return transactionService.getAllTransactions(pageable);
    }

    @Operation(summary = "Get transactions for a specific account")
    @GetMapping("/account/{accountId}")
    public Page<TransactionResponseDTO> getTransactionsByAccount(
            @PathVariable Long accountId,
            @PageableDefault(size = 10, sort = "timestamp")
            Pageable pageable) {
        return transactionService.getTransactionsByAccount(
                accountId, pageable);
    }

    @Operation(summary = "Get transactions by type")
    @GetMapping("/type/{type}")
    public Page<TransactionResponseDTO> getTransactionsByType(
            @PathVariable TransactionType type,
            @PageableDefault(size = 10, sort = "timestamp")
            Pageable pageable) {
        return transactionService.getTransactionsByType(type, pageable);
    }
}
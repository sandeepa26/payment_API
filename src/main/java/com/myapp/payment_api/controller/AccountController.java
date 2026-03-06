package com.myapp.payment_api.controller;

import com.myapp.payment_api.dto.AccountRequestDTO;
import com.myapp.payment_api.dto.AccountResponseDTO;
import com.myapp.payment_api.service.AccountService;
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
@RequestMapping("/api/v1/accounts")
@Tag(name = "Accounts", description = "Account management endpoints")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(summary = "Create a new account")
    @ApiResponse(responseCode = "201", description = "Account created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input or email already exists")
    @PostMapping
    public ResponseEntity<AccountResponseDTO> createAccount(
            @Valid @RequestBody AccountRequestDTO request) {
        return new ResponseEntity<>(
                accountService.createAccount(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Get account by ID")
    @ApiResponse(responseCode = "200", description = "Account found")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @GetMapping("/{id}")
    public AccountResponseDTO getAccountById(@PathVariable Long id) {
        return accountService.getAccountById(id);
    }

    @Operation(summary = "Get all accounts (paginated)")
    @GetMapping
    public Page<AccountResponseDTO> getAllAccounts(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return accountService.getAllAccounts(pageable);
    }

    @Operation(summary = "Freeze an account")
    @ApiResponse(responseCode = "200", description = "Account frozen")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @PatchMapping("/{id}/freeze")
    public AccountResponseDTO freezeAccount(@PathVariable Long id) {
        return accountService.freezeAccount(id);
    }

    @Operation(summary = "Unfreeze an account")
    @ApiResponse(responseCode = "200", description = "Account unfrozen")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @PatchMapping("/{id}/unfreeze")
    public AccountResponseDTO unfreezeAccount(@PathVariable Long id) {
        return accountService.unfreezeAccount(id);
    }
}
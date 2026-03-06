package com.myapp.payment_api.service;


import com.myapp.payment_api.dto.AccountRequestDTO;
import com.myapp.payment_api.dto.AccountResponseDTO;
import com.myapp.payment_api.exception.BadRequestException;
import com.myapp.payment_api.exception.ResourceNotFoundException;
import com.myapp.payment_api.model.Account;
import com.myapp.payment_api.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AccountService {

    private static final Logger log=LoggerFactory.getLogger(AccountService.class);
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository){
        this.accountRepository=accountRepository;

    }

    // Entity to Response DTO
    private AccountResponseDTO toResponseDTO(Account account) {
        return new AccountResponseDTO(
                account.getId(),
                account.getOwnerName(),
                account.getEmail(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }

    // ===== CREATE ACCOUNT =====
    @Transactional
    public AccountResponseDTO createAccount(AccountRequestDTO request) {

        log.info("Creating account for: {}", request.getOwnerName());

        // Check if email already exists
        if (accountRepository.existsByEmail(request.getEmail())) {
            log.error("Email already registered: {}", request.getEmail());
            throw new BadRequestException(
                    "Email already registered: " + request.getEmail());
        }

        Account account = new Account();
        account.setOwnerName(request.getOwnerName());
        account.setEmail(request.getEmail());
        account.setBalance(request.getBalance());

        Account saved = accountRepository.save(account);

        log.info("Account created: id={}, email={}",
                saved.getId(), saved.getEmail());

        return toResponseDTO(saved);
    }

    //Get account by Id
    @Transactional(readOnly = true)
    public AccountResponseDTO getAccountById(Long id) {

        log.info("Fetching account: {}", id);

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Account not found: {}", id);
                    return new ResourceNotFoundException(
                            "Account with id " + id + " not found");
                });

        return toResponseDTO(account);
    }

    ///Get all the accounts
    @Transactional(readOnly = true)
    public Page<AccountResponseDTO> getAllAccounts(Pageable pageable) {

        log.info("Fetching all accounts, page: {}", pageable.getPageNumber());

        return accountRepository.findAll(pageable)
                .map(account -> toResponseDTO(account));
    }

    // Freeze Account
    @Transactional
    public AccountResponseDTO freezeAccount(Long id) {

        log.info("Freezing account: {}", id);

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Account not found: {}", id);
                    return new ResourceNotFoundException(
                            "Account with id " + id + " not found");
                });

        account.setStatus(com.myapp.payment_api.enums.AccountStatus.FROZEN);
        Account saved = accountRepository.save(account);

        log.info("Account frozen: id={}", saved.getId());

        return toResponseDTO(saved);
    }

    //Unfreeze account
    @Transactional
    public AccountResponseDTO unfreezeAccount(Long id) {

        log.info("Unfreezing account: {}", id);

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Account not found: {}", id);
                    return new ResourceNotFoundException(
                            "Account with id " + id + " not found");
                });

        account.setStatus(com.myapp.payment_api.enums.AccountStatus.ACTIVE);
        Account saved = accountRepository.save(account);

        log.info("Account unfrozen: id={}", saved.getId());

        return toResponseDTO(saved);
    }
}

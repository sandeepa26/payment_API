package com.myapp.payment_api.dto;

import com.myapp.payment_api.enums.AccountStatus;
import java.time.LocalDateTime;

public class AccountResponseDTO {

    private Long id;
    private String ownerName;
    private String email;
    private double balance;
    private AccountStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AccountResponseDTO(Long id, String ownerName, String email,
                              double balance, AccountStatus status,
                              LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.ownerName = ownerName;
        this.email = email;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters only
    public Long getId() { return id; }
    public String getOwnerName() { return ownerName; }
    public String getEmail() { return email; }
    public double getBalance() { return balance; }
    public AccountStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}

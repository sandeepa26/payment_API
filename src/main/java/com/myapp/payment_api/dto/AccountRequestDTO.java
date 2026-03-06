package com.myapp.payment_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public class AccountRequestDTO {

    @Schema(description = "Full name of the account owner", example="Ahmed hassan")
    @NotBlank(message = "owner name is required")
    @Size(min=2, max=100, message="Name must be 2-100 chracters")
    private String ownerName;

    @Schema(description = "Email address", example = "ahmed@email.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @Schema(description="Initial balance", example="5000")
    @Positive(message = "Balance must be greater than zero")
    private double balance;

    public AccountRequestDTO(){}

    // Getters and Setters
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

}

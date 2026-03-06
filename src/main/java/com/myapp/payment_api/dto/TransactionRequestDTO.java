package com.myapp.payment_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public class TransactionRequestDTO {

    @Schema(description = "Sender account ID (required for TRANSFER)", example = "1")
    private Long senderId;

    @Schema(description = "Receiver account ID (required for TRANSFER)", example = "2")
    private Long receiverId;

    @Schema(description = "Amount", example = "500")
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Double amount;

    @Schema(description = "Description", example = "Rent payment")
    @Size(max = 200, message = "Description max 200 characters")
    private String description;

    public TransactionRequestDTO() {}

    // Getters and Setters
    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }

    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

package com.myapp.payment_api.dto;

import com.myapp.payment_api.enums.TransactionStatus;
import com.myapp.payment_api.enums.TransactionType;
import java.time.LocalDateTime;

public class TransactionResponseDTO {

    private Long id;
    private String senderName;
    private String receiverName;
    private double amount;
    private String description;
    private TransactionType type;
    private TransactionStatus status;
    private LocalDateTime timestamp;

    public TransactionResponseDTO(Long id, String senderName,
                                  String receiverName, double amount, String description,
                                  TransactionType type, TransactionStatus status,
                                  LocalDateTime timestamp) {
        this.id = id;
        this.senderName = senderName;
        this.receiverName = receiverName;
        this.amount = amount;
        this.description = description;
        this.type = type;
        this.status = status;
        this.timestamp = timestamp;
    }

    // Getters only
    public Long getId() { return id; }
    public String getSenderName() { return senderName; }
    public String getReceiverName() { return receiverName; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public TransactionType getType() { return type; }
    public TransactionStatus getStatus() { return status; }
    public LocalDateTime getTimestamp() { return timestamp; }
}

package com.myapp.payment_api.model;

import com.myapp.payment_api.enums.TransactionStatus;
import com.myapp.payment_api.enums.TransactionType;
import jakarta.persistence.*;
import org.hibernate.annotations.ManyToAny;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")

public class Transaction {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="sender_id")
    private Account sender;

    @ManyToOne
    @JoinColumn(name="receiver_id")
    private Account receiver;

    @Column(nullable=false)
    private double amount;

    @Column(length=200)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;

    @Column(nullable = false, updatable=false)
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate(){
        this.timestamp=LocalDateTime.now();
    }

    public Transaction(){}

    //Getter and Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Account getSender() { return sender; }
    public void setSender(Account sender) { this.sender = sender; }

    public Account getReceiver() { return receiver; }
    public void setReceiver(Account receiver) { this.receiver = receiver; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}



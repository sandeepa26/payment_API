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
}

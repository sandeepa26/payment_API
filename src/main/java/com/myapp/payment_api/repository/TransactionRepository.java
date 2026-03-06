package com.myapp.payment_api.repository;

import com.myapp.payment_api.enums.TransactionType;
import com.myapp.payment_api.model.Account;
import com.myapp.payment_api.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

public interface TransactionRepository extends JpaRepository<Transaction,Long>{

    // Find all transactions where this account is sender OR receiver
    Page<Transaction> findBySenderOrReceiver(
            Account sender, Account receiver, Pageable pageable);

    // Find all transactions by type (DEPOSIT, WITHDRAWAL, TRANSFER)
    Page<Transaction> findByType(TransactionType type, Pageable pageable);
}

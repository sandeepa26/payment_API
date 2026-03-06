package com.myapp.payment_api.repository;

import com.myapp.payment_api.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRepository extends JpaRepository<Account,Long>{
    boolean existsByEmail(String email);
}
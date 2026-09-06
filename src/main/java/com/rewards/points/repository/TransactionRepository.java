package com.rewards.points.repository;

import com.rewards.points.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    
    Transaction findByTransactionId(String transactionId);
}
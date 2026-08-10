package com.rewards.points.Repository;

import com.rewards.points.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {

    @Query("SELECT t FROM Transaction t JOIN FETCH t.customer")
    List<Transaction> findAllWithCustomers();

    Transaction findByTransactionId(String transactionId);
}
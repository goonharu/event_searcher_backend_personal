package com.example.ssc.model;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Transaction findByStripeId(String stripeSessionId);

    @Modifying
    @Transactional
    @Query("UPDATE Transaction t SET t.status = 'EXPIRED' WHERE t.status = 'PENDING' AND t.createdAt < :cutoffTime")
    void cancelExpiredTransactions(@Param("cutoffTime") LocalDateTime cutoffTime);

    @Query(value = "SELECT * FROM transactions AS t WHERE t.user_id = :u_id", nativeQuery = true)
    List<Transaction> findByUser_Id(@Param("u_id") long u_id);
}
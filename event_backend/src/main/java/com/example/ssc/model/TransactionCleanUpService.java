package com.example.ssc.model;



import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TransactionCleanUpService {

    private final TransactionRepository transactionRepository;

    public TransactionCleanUpService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Scheduled(fixedRate = 5000)
    public void cleanupTransactions() {
        LocalDateTime tenMinsAgo = LocalDateTime.now().minusMinutes(10);

        transactionRepository.cancelExpiredTransactions(tenMinsAgo);
    }
}

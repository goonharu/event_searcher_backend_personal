package com.example.ssc.Transaction;


import com.example.ssc.model.Transaction;
import com.example.ssc.model.TransactionRepository;
import com.example.ssc.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {
    @Autowired
    TransactionRepository transactionRepository;

    public List<Transaction> getAllUsersTransactions(long id){
        System.out.println("getAllUsersTransactions");
        System.out.println("getAllUsersTransactions");
        System.out.println("getAllUsersTransactions");
        System.out.println("getAllUsersTransactions");
        System.out.println("getAllUsersTransactions");
        System.out.println("getAllUsersTransactions");
        System.out.println("getAllUsersTransactions");
        System.out.println("getAllUsersTransactions");
        System.out.println("getAllUsersTransactions");
        System.out.println("getAllUsersTransactions");
        System.out.println("getAllUsersTransactions");

        for (Transaction t : transactionRepository.findByUser_Id(id)){
            System.out.println(t.toString());
        }
        return transactionRepository.findByUser_Id(id);
    }
}

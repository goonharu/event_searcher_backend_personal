package com.example.ssc.Transaction;


import com.example.ssc.model.Transaction;
import com.example.ssc.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/transaction")
@CrossOrigin(origins = "http://localhost:5173")
public class TransactionController {

    @Autowired
    TransactionService transactionService;


    @GetMapping("/owned_transactions/{id}")
    public List<Transaction> getTransactions(@PathVariable long id) {
        return transactionService.getAllUsersTransactions(id);
    }
}

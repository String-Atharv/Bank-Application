// TransactionServiceImpl.java
package Project.Banking.Application.service.impl;

import Project.Banking.Application.model.Account;
import Project.Banking.Application.model.Transaction;
import Project.Banking.Application.repository.TransactionRepository;
import Project.Banking.Application.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Override
    public Transaction creditAccount(Account account, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }

        // Update account balance
        account.setBalance(account.getBalance().add(amount));

        // Create and save transaction record
        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(amount);
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setDescription(description != null ? description : "Account deposit");

        return transactionRepository.save(transaction);
    }

    @Override
    public Transaction debitAccount(Account account, BigDecimal amount, String description) throws Exception {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Debit amount must be positive");
        }

        // Check for sufficient funds
        if (account.getBalance().compareTo(amount) < 0) {
            throw new Exception("Insufficient funds in account: " + account.getAccountNumber());
        }

        // Update account balance
        account.setBalance(account.getBalance().subtract(amount));

        // Create and save transaction record
        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(amount);
        transaction.setType(Transaction.TransactionType.WITHDRAWAL);
        transaction.setDescription(description != null ? description : "Account withdrawal");

        return transactionRepository.save(transaction);
    }

    @Override
    public List<Transaction> getAccountStatement(Account account) {
        return transactionRepository.findByAccountOrderByTimestampDesc(account);
    }
}
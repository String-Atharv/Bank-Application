// BankingServiceImpl.java
package Project.Banking.Application.service.impl;

import Project.Banking.Application.model.Account;
import Project.Banking.Application.model.Transaction;
import Project.Banking.Application.repository.TransactionRepository;
import Project.Banking.Application.service.AccountService;
import Project.Banking.Application.service.BankingService;
import Project.Banking.Application.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class BankingServiceImpl implements BankingService {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Override
    public Transaction deposit(String accountNumber, BigDecimal amount, String description) {
        Account account = accountService.findByAccountNumber(accountNumber);
        return transactionService.creditAccount(account, amount, description);
    }

    @Override
    public Transaction withdraw(String accountNumber, BigDecimal amount, String description) throws Exception {
        Account account = accountService.findByAccountNumber(accountNumber);
        return transactionService.debitAccount(account, amount, description);
    }

    @Override
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount, String description) throws Exception {
        // Validate accounts are different
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account fromAccount = accountService.findByAccountNumber(fromAccountNumber);
        Account toAccount = accountService.findByAccountNumber(toAccountNumber);

        // Perform withdrawal from source account
        transactionService.debitAccount(fromAccount, amount,
                description != null ? "Transfer to " + toAccountNumber + ": " + description : "Transfer to " + toAccountNumber);

        // Perform deposit to target account
        transactionService.creditAccount(toAccount, amount,
                description != null ? "Transfer from " + fromAccountNumber + ": " + description : "Transfer from " + fromAccountNumber);
    }

    @Override
    public BigDecimal getBalance(String accountNumber) {
        return accountService.getBalance(accountNumber);
    }

    @Override
    public List<Transaction> getAccountStatement(Account account) {
        return transactionRepository.findByAccountOrderByTimestampDesc(account);
    }
}
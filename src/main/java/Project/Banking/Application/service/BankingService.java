
package Project.Banking.Application.service;

import Project.Banking.Application.model.Account;
import Project.Banking.Application.model.Transaction;
import java.math.BigDecimal;
import java.util.List;

public interface BankingService {
    Transaction deposit(String accountNumber, BigDecimal amount, String description);
    Transaction withdraw(String accountNumber, BigDecimal amount, String description) throws Exception;
    void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount, String description) throws Exception;
    BigDecimal getBalance(String accountNumber);
    List<Transaction> getAccountStatement(Account account); // Add this method
}
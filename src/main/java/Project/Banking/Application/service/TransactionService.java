// TransactionService.java
package Project.Banking.Application.service;

import Project.Banking.Application.model.Account;
import Project.Banking.Application.model.Transaction;
import java.math.BigDecimal;
import java.util.List;

public interface TransactionService {
    Transaction creditAccount(Account account, BigDecimal amount, String description);
    Transaction debitAccount(Account account, BigDecimal amount, String description) throws Exception;
    List<Transaction> getAccountStatement(Account account);
}
// AccountService.java
package Project.Banking.Application.service;

import Project.Banking.Application.model.Account;
import Project.Banking.Application.model.User;
import java.math.BigDecimal;

public interface AccountService {
    Account createAccountForUser(User user);
    Account findByAccountNumber(String accountNumber);
    BigDecimal getBalance(String accountNumber);
}
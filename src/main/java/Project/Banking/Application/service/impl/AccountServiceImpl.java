// AccountServiceImpl.java
package Project.Banking.Application.service.impl;

import Project.Banking.Application.model.Account;
import Project.Banking.Application.model.User;
import Project.Banking.Application.repository.AccountRepository;
import Project.Banking.Application.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Random;

@Service
@Transactional
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Override
    public Account createAccountForUser(User user) {
        // Generate a unique account number
        String accountNumber = generateAccountNumber();

        // Check if account number already exists (very unlikely but good practice)
        while (accountRepository.findByAccountNumber(accountNumber).isPresent()) {
            accountNumber = generateAccountNumber();
        }

        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setBalance(BigDecimal.ZERO);
        account.setUser(user);

        return accountRepository.save(account);
    }

    @Override
    public Account findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
    }

    @Override
    public BigDecimal getBalance(String accountNumber) {
        Account account = findByAccountNumber(accountNumber);
        return account.getBalance();
    }

    // Helper method to generate a random 10-digit account number
    private String generateAccountNumber() {
        Random random = new Random();
        StringBuilder accountNumber = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            accountNumber.append(random.nextInt(10));
        }
        return accountNumber.toString();
    }
}
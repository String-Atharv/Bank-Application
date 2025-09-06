// EmailService.java
package Project.Banking.Application.service;

import Project.Banking.Application.model.User;

import java.math.BigDecimal;

public interface EmailService {
    void sendWelcomeEmail(User user, String accountNumber);
    void sendTransactionAlert(User user, String transactionType, BigDecimal amount, BigDecimal newBalance, String description);
    void sendTransferConfirmation(User sender, User recipient, BigDecimal amount, String description);
}
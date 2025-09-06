// AccountResponse.java
package Project.Banking.Application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountResponse {
    private String accountNumber;
    private BigDecimal balance;
    private String fullName;
    private LocalDateTime createdAt;

    // Constructors
    public AccountResponse() {}

    public AccountResponse(String accountNumber, BigDecimal balance, String fullName, LocalDateTime createdAt) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.fullName = fullName;
        this.createdAt = createdAt;
    }

    // Getters and setters
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
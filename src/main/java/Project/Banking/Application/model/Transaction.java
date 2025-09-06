package Project.Banking.Application.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING) // Stores the enum value as a String (e.g., "DEPOSIT")
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    private String description;

    // Many-to-One relationship: Many transactions can belong to one account
    @ManyToOne
    @JoinColumn(name = "account_number", nullable = false) // Foreign key to Account
    private Account account;

    // Constructor that automatically sets the timestamp
    public Transaction() {
        this.timestamp = LocalDateTime.now();
    }

    // Enum to define transaction types
    public enum TransactionType {
        DEPOSIT, WITHDRAWAL, TRANSFER_OUT, TRANSFER_IN
    }
}
package Project.Banking.Application.service.impl;

import Project.Banking.Application.model.User;
import Project.Banking.Application.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Override
    @Async
    public void sendWelcomeEmail(User user, String accountNumber) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("Welcome to Our Bank!");
            message.setText(
                    "Dear " + user.getFullName() + ",\n\n" +
                            "Welcome to Our Bank! Your account has been successfully created.\n" +
                            "Your account number is: " + accountNumber + "\n\n" +
                            "Thank you for choosing us!\n\n" +
                            "Best regards,\n" +
                            "Bank Team"
            );

            mailSender.send(message);
            System.out.println(" Welcome email sent to: " + user.getEmail());

        } catch (Exception e) {
            System.err.println(" Failed to send welcome email to " + user.getEmail() + ": " + e.getMessage());
            throw new RuntimeException("Email sending failed", e); // Optional: rethrow if you want
        }
    }

    @Override
    @Async
    public void sendTransactionAlert(User user, String transactionType, BigDecimal amount, BigDecimal newBalance, String description) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("Transaction Alert: " + transactionType);
            message.setText(
                    "Dear " + user.getFullName() + ",\n\n" +
                            "A transaction has been made on your account:\n" +
                            "Type: " + transactionType + "\n" +
                            "Amount: $" + amount + "\n" +
                            "Description: " + description + "\n" +
                            "New Balance: $" + newBalance + "\n\n" +
                            "Best regards,\nBank Team"
            );

            mailSender.send(message);
            System.out.println(" Transaction alert sent to: " + user.getEmail());

        } catch (Exception e) {
            System.err.println(" Failed to send transaction alert: " + e.getMessage());
        }
    }

    @Override
    @Async
    public void sendTransferConfirmation(User sender, User recipient, BigDecimal amount, String description) {
        try {
            // Send to sender
            SimpleMailMessage senderMessage = new SimpleMailMessage();
            senderMessage.setTo(sender.getEmail());
            senderMessage.setSubject("Transfer Confirmation");
            senderMessage.setText(
                    "Dear " + sender.getFullName() + ",\n\n" +
                            "You have successfully transferred $" + amount + " to " + recipient.getFullName() + "\n" +
                            "Description: " + description + "\n\n" +
                            "Best regards,\nBank Team"
            );

            // Send to recipient
            SimpleMailMessage recipientMessage = new SimpleMailMessage();
            recipientMessage.setTo(recipient.getEmail());
            recipientMessage.setSubject("Funds Received");
            recipientMessage.setText(
                    "Dear " + recipient.getFullName() + ",\n\n" +
                            "You have received $" + amount + " from " + sender.getFullName() + "\n" +
                            "Description: " + description + "\n\n" +
                            "Best regards,\nBank Team"
            );

            mailSender.send(senderMessage);
            mailSender.send(recipientMessage);

            System.out.println(" Transfer confirmations sent to both parties");

        } catch (Exception e) {
            System.err.println(" Failed to send transfer confirmations: " + e.getMessage());
        }
    }
}
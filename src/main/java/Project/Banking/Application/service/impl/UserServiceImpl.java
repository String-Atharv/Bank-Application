package Project.Banking.Application.service.impl;

import Project.Banking.Application.dto.RegistrationRequest;
import Project.Banking.Application.model.User;
import Project.Banking.Application.model.Account;
import Project.Banking.Application.repository.UserRepository;
import Project.Banking.Application.service.AccountService;
import Project.Banking.Application.service.EmailService;
import Project.Banking.Application.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountService accountService;

    @Autowired
    private EmailService emailService;

    @Override
    public User registerUser(RegistrationRequest registrationRequest) {
        // 1. Validate password match
        if (!registrationRequest.getPassword().equals(registrationRequest.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        // 2. Check if user already exists by email
        if (userRepository.existsByEmail(registrationRequest.getEmail())) {
            throw new RuntimeException("User already exists with email: " + registrationRequest.getEmail());
        }

        // 3. Check if phone number already exists
        if (userRepository.existsByPhoneNumber(registrationRequest.getPhoneNumber())) {
            throw new RuntimeException("User already exists with phone number: " + registrationRequest.getPhoneNumber());
        }

        // 4. Create and populate User entity from RegistrationRequest DTO
        User user = new User();
        user.setFullName(registrationRequest.getFullName());
        user.setDateOfBirth(registrationRequest.getDateOfBirth());
        user.setAddress(registrationRequest.getAddress());
        user.setPhoneNumber(registrationRequest.getPhoneNumber());
        user.setEmail(registrationRequest.getEmail());

        // 5. Encode the password before saving
        user.setPassword(passwordEncoder.encode(registrationRequest.getPassword()));

        // 6. Save the user to database first
        User savedUser = userRepository.save(user);

        // 7. Create a bank account for the user
        Account account = accountService.createAccountForUser(savedUser);

        // 8. Set the account to the user and update
        savedUser.setAccount(account);
        User finalUser = userRepository.save(savedUser); // Update user with account reference

        // 9. Send welcome email - BUT DON'T LET EMAIL FAILURES BREAK REGISTRATION
        try {
            emailService.sendWelcomeEmail(finalUser, account.getAccountNumber());
            System.out.println(" Welcome email sent successfully to: " + finalUser.getEmail());
        } catch (Exception e) {
            // This is the key fix: Log the error but don't throw exception
            System.err.println(" Failed to send welcome email: " + e.getMessage());
            System.err.println(" But registration completed successfully! User: " + finalUser.getEmail());
            // Registration continues successfully even if email fails
        }

        // 10. Return the saved user (registration is successful regardless of email)
        System.out.println(" User registered successfully: " + finalUser.getEmail());
        System.out.println(" Account created: " + account.getAccountNumber());

        return finalUser;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    @Override
    public boolean userExists(String email) {
        return userRepository.existsByEmail(email);
    }
}
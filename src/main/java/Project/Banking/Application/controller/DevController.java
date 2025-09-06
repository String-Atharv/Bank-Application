package Project.Banking.Application.controller;

import Project.Banking.Application.model.User;
import Project.Banking.Application.model.Account;
import Project.Banking.Application.repository.UserRepository;
import Project.Banking.Application.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class DevController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    // Bypass login - auto login to first user
    @GetMapping("/dev/login")
    public String devLogin(RedirectAttributes redirectAttributes) {
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "No users found in database");
            return "redirect:/register";
        }

        // Auto login to first user
        User firstUser = users.get(0);
        redirectAttributes.addFlashAttribute("success", "Auto-login as: " + firstUser.getEmail());
        return "redirect:/banking/dashboard";
    }

    // Create test user
    @PostMapping("/dev/create-test-user")
    public String createTestUser(RedirectAttributes redirectAttributes) {
        try {
            // Create test user
            User user = new User();
            user.setFullName("Test User");
            user.setEmail("test@bank.com");
            user.setPassword("$2a$10$dummyEncodedPasswordForTesting"); // encoded "password"
            user.setPhoneNumber("+1234567890");
            user.setAddress("Test Address");
            user.setDateOfBirth(LocalDate.of(1990, 1, 1));

            User savedUser = userRepository.save(user);

            // Create test account
            Account account = new Account();
            account.setAccountNumber("1000000001");
            account.setBalance(new BigDecimal("1000.00"));
            account.setUser(savedUser);

            accountRepository.save(account);

            redirectAttributes.addFlashAttribute("success", "Test user created: test@bank.com / password");
            return "redirect:/login";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create test user: " + e.getMessage());
            return "redirect:/register";
        }
    }

    // View all users (for debugging)
    @GetMapping("/dev/users")
    public String viewAllUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "dev/users";
    }

    // Direct access to dashboard
    @GetMapping("/dev/dashboard")
    public String devDashboard(Model model) {
        List<User> users = userRepository.findAll();
        if (!users.isEmpty()) {
            model.addAttribute("user", users.get(0));
            if (users.get(0).getAccount() != null) {
                model.addAttribute("account", users.get(0).getAccount());
                model.addAttribute("balance", users.get(0).getAccount().getBalance());
            }
        }
        return "banking/dashboard";
    }
}
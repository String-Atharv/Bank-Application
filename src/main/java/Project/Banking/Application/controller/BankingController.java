// BankingController.java
package Project.Banking.Application.controller;

import Project.Banking.Application.dto.*;
import Project.Banking.Application.model.Transaction;
import Project.Banking.Application.model.User;
import Project.Banking.Application.service.BankingService;
import Project.Banking.Application.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/banking")
public class BankingController {

    @Autowired
    private BankingService bankingService;

    @Autowired
    private UserService userService;

    // Dashboard - Show account overview
    // BankingController.java - Update the showDashboard method
    @GetMapping("/dashboard")
    public String showDashboard(Model model, Authentication authentication) {
        String email = authentication.getName();
        User user = userService.findByEmail(email);

        // Check if user has an account
        if (user.getAccount() != null) {
            BigDecimal balance = bankingService.getBalance(user.getAccount().getAccountNumber());
            List<Transaction> transactions = bankingService.getAccountStatement(user.getAccount());

            model.addAttribute("account", user.getAccount());
            model.addAttribute("balance", balance);
            model.addAttribute("transactions", transactions);
        } else {
            // Handle case where user doesn't have an account yet
            model.addAttribute("account", null);
            model.addAttribute("balance", BigDecimal.ZERO);
            model.addAttribute("transactions", Collections.emptyList());
        }

        model.addAttribute("user", user);
        return "banking/dashboard";
    }

    // Show deposit form
    @GetMapping("/deposit")
    public String showDepositForm(Model model) {
        model.addAttribute("transactionRequest", new TransactionRequest());
        return "banking/deposit";
    }

    // Process deposit
    @PostMapping("/deposit")
    public String processDeposit(@Valid @ModelAttribute TransactionRequest transactionRequest,
                                 BindingResult result,
                                 Model model,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "banking/deposit";
        }

        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email);

            Transaction transaction = bankingService.deposit(
                    transactionRequest.getAccountNumber(),
                    transactionRequest.getAmount(),
                    transactionRequest.getDescription()
            );

            redirectAttributes.addFlashAttribute("successMessage",
                    "Deposit successful! $" + transactionRequest.getAmount() + " has been added to your account.");
            return "redirect:/banking/dashboard";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "banking/deposit";
        }
    }

    // Show withdrawal form
    @GetMapping("/withdraw")
    public String showWithdrawForm(Model model) {
        model.addAttribute("transactionRequest", new TransactionRequest());
        return "banking/withdraw";
    }

    // Process withdrawal
    @PostMapping("/withdraw")
    public String processWithdraw(@Valid @ModelAttribute TransactionRequest transactionRequest,
                                  BindingResult result,
                                  Model model,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "banking/withdraw";
        }

        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email);

            Transaction transaction = bankingService.withdraw(
                    transactionRequest.getAccountNumber(),
                    transactionRequest.getAmount(),
                    transactionRequest.getDescription()
            );

            redirectAttributes.addFlashAttribute("successMessage",
                    "Withdrawal successful! $" + transactionRequest.getAmount() + " has been withdrawn from your account.");
            return "redirect:/banking/dashboard";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "banking/withdraw";
        }
    }

    // Show transfer form
    @GetMapping("/transfer")
    public String showTransferForm(Model model) {
        model.addAttribute("transferRequest", new TransferRequest());
        return "banking/transfer";
    }

    // Process transfer
    @PostMapping("/transfer")
    public String processTransfer(@Valid @ModelAttribute TransferRequest transferRequest,
                                  BindingResult result,
                                  Model model,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "banking/transfer";
        }

        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email);

            bankingService.transfer(
                    transferRequest.getFromAccount(),
                    transferRequest.getToAccount(),
                    transferRequest.getAmount(),
                    transferRequest.getDescription()
            );

            redirectAttributes.addFlashAttribute("successMessage",
                    "Transfer successful! $" + transferRequest.getAmount() + " has been transferred.");
            return "redirect:/banking/dashboard";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "banking/transfer";
        }
    }

    // Show balance
    @GetMapping("/balance")
    public String showBalance(Authentication authentication, Model model) {
        String email = authentication.getName();
        User user = userService.findByEmail(email);

        if (user.getAccount() != null) {
            BigDecimal balance = bankingService.getBalance(user.getAccount().getAccountNumber());
            model.addAttribute("balance", balance);
            model.addAttribute("accountNumber", user.getAccount().getAccountNumber());
        }

        return "banking/balance";
    }
}
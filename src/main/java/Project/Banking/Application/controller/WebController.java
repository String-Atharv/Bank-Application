package Project.Banking.Application.controller;

import Project.Banking.Application.dto.RegistrationRequest;
import Project.Banking.Application.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WebController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("registrationRequest", new RegistrationRequest());
        return "register";
    }

    // ADD THIS POST METHOD - This was missing!
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute RegistrationRequest registrationRequest,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            userService.registerUser(registrationRequest);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Please check your email for account details.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String showDashboard() {
        return "banking/dashboard";
    }

    @GetMapping("/dev/tools")
    public String devTools() {
        return "dev/tools";
    }

    @GetMapping("/dev/bye-login")
    public String bypassLogin() {
        return "redirect:/banking/dashboard";
    }
}
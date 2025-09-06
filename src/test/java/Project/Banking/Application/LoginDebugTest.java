package Project.Banking.Application;

import Project.Banking.Application.dto.RegistrationRequest;
import Project.Banking.Application.model.User;
import Project.Banking.Application.repository.UserRepository;
import Project.Banking.Application.security.CustomUserDetailsService;
import Project.Banking.Application.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class LoginDebugTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Test
    @Rollback(false) // Keep data for inspection
    void debugLoginIssues() {
        System.out.println("=== DEBUGGING LOGIN ISSUES ===");

        // 1. Create a test user
        RegistrationRequest request = new RegistrationRequest();
        request.setFullName("Test User");
        request.setDateOfBirth(java.time.LocalDate.of(1990, 1, 1));
        request.setAddress("Test Address");
        request.setPhoneNumber("+1234567890");
        request.setEmail("testlogin@example.com");
        request.setPassword("Password123");
        request.setConfirmPassword("Password123");

        // 2. Register the user
        User registeredUser = userService.registerUser(request);
        System.out.println("✅ User registered: " + registeredUser.getEmail());

        // 3. Check if user exists in database
        User dbUser = userRepository.findByEmail("testlogin@example.com")
                .orElseThrow(() -> new RuntimeException("User not found in database!"));
        System.out.println("✅ User found in database: " + dbUser.getEmail());
        System.out.println("   Stored password: " + dbUser.getPassword());

        // 4. Test password encoding manually
        String rawPassword = "Password123";
        boolean passwordMatches = passwordEncoder.matches(rawPassword, dbUser.getPassword());
        System.out.println("✅ Password matches: " + passwordMatches);
        System.out.println("   Raw password: " + rawPassword);
        System.out.println("   Encoded matches stored: " + passwordMatches);

        if (!passwordMatches) {
            System.out.println("❌ PASSWORD ENCODING ISSUE DETECTED!");
            System.out.println("   Try encoding manually: " + passwordEncoder.encode(rawPassword));
        }

        // 5. Test UserDetailsService
        try {
            UserDetails userDetails = userDetailsService.loadUserByUsername("testlogin@example.com");
            System.out.println("✅ UserDetails loaded: " + userDetails.getUsername());
            System.out.println("   UserDetails password: " + userDetails.getPassword());

            // Check if UserDetails password matches
            boolean userDetailsMatches = passwordEncoder.matches(rawPassword, userDetails.getPassword());
            System.out.println("✅ UserDetails password matches: " + userDetailsMatches);

        } catch (Exception e) {
            System.out.println("❌ UserDetailsService error: " + e.getMessage());
        }

        // 6. Test AuthenticationManager
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            "testlogin@example.com",
                            "Password123"
                    )
            );
            System.out.println("✅ Authentication successful: " + authentication.isAuthenticated());
            System.out.println("   Principal: " + authentication.getPrincipal());

        } catch (Exception e) {
            System.out.println("❌ Authentication failed: " + e.getMessage());
            System.out.println("   Exception type: " + e.getClass().getSimpleName());
        }

        // 7. Test wrong password
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            "testlogin@example.com",
                            "WrongPassword"
                    )
            );
            System.out.println("❌ WRONG: Authentication should have failed with wrong password!");
        } catch (Exception e) {
            System.out.println("✅ Correctly rejected wrong password: " + e.getMessage());
        }

        System.out.println("=== LOGIN DEBUG COMPLETE ===");
    }

    @Test
    void testManualPasswordEncoding() {
        System.out.println("=== TESTING PASSWORD ENCODING ===");

        String rawPassword = "Password123";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        System.out.println("Raw password: " + rawPassword);
        System.out.println("Encoded password: " + encodedPassword);
        System.out.println("Matches check: " + passwordEncoder.matches(rawPassword, encodedPassword));

        // Test multiple encodings
        for (int i = 0; i < 3; i++) {
            String newEncoded = passwordEncoder.encode(rawPassword);
            boolean matches = passwordEncoder.matches(rawPassword, newEncoded);
            System.out.println("Encoding " + (i+1) + ": " + newEncoded + " | Matches: " + matches);
            assertThat(matches).isTrue();
        }

        System.out.println("✅ Password encoding works correctly");
    }
}
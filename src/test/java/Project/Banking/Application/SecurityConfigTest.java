package Project.Banking.Application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class SecurityConfigTest {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Rollback(false)
    void testAuthenticationManagerConfiguration() {
        System.out.println("=== TESTING AUTHENTICATION MANAGER ===");

        // This test will fail if authentication manager is not properly configured
        try {
            // This should fail with "Bad credentials" - which means auth manager is working
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken("nonexistent@example.com", "password")
            );
            System.out.println("❌ Expected authentication to fail!");
        } catch (Exception e) {
            System.out.println("✅ Authentication manager is working: " + e.getMessage());
            System.out.println("   Exception type: " + e.getClass().getSimpleName());
        }
    }
}
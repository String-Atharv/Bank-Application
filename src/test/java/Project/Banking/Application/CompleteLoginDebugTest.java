package Project.Banking.Application;

import Project.Banking.Application.controller.AuthController;
import Project.Banking.Application.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class CompleteLoginDebugTest {

    @Autowired
    private AuthController authController;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    @Rollback(false)
    void testCompleteLoginFlow() {
        System.out.println("=== COMPLETE LOGIN FLOW DEBUG ===");

        // 1. Test AuthenticationManager directly
        System.out.println("1. Testing AuthenticationManager...");
        try {
            var auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken("testlogin@example.com", "Password123")
            );
            System.out.println("   ✅ AuthenticationManager success: " + auth.isAuthenticated());
        } catch (Exception e) {
            System.out.println("   ❌ AuthenticationManager failed: " + e.getMessage());
            return;
        }

        // 2. Test UserDetailsService
        System.out.println("2. Testing UserDetailsService...");
        try {
            UserDetails userDetails = userDetailsService.loadUserByUsername("testlogin@example.com");
            System.out.println("   ✅ UserDetailsService success: " + userDetails.getUsername());
        } catch (Exception e) {
            System.out.println("   ❌ UserDetailsService failed: " + e.getMessage());
            return;
        }

        // 3. Test JWT Token Generation
        System.out.println("3. Testing JWT Token Generation...");
        try {
            UserDetails userDetails = userDetailsService.loadUserByUsername("testlogin@example.com");
            String token = jwtUtil.generateToken(userDetails);
            System.out.println("   ✅ JWT Token generated: " + (token != null));
            System.out.println("   Token length: " + token.length());
            System.out.println("   Token sample: " + (token != null ? token.substring(0, Math.min(50, token.length())) + "..." : "null"));
        } catch (Exception e) {
            System.out.println("   ❌ JWT Generation failed: " + e.getMessage());
            return;
        }

        // 4. Test AuthController Endpoint
        System.out.println("4. Testing AuthController endpoint...");
        try {
            AuthController.AuthenticationRequest request = new AuthController.AuthenticationRequest();
            request.setEmail("testlogin@example.com");
            request.setPassword("Password123");

            ResponseEntity<?> response = authController.createAuthenticationToken(request);
            System.out.println("   ✅ AuthController response status: " + response.getStatusCode());

            if (response.getBody() instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> body = (Map<String, Object>) response.getBody();
                System.out.println("   Response body: " + body);

                // FIXED: Use String key instead of wildcard
                assertThat(body.containsKey("token")).isTrue();
                String token = (String) body.get("token");
                System.out.println("   JWT Token received: " + (token != null ? token.substring(0, Math.min(50, token.length())) + "..." : "null"));

                // Validate the token
                if (token != null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername("testlogin@example.com");
                    boolean valid = jwtUtil.validateToken(token, userDetails);
                    System.out.println("   Token validation: " + valid);
                }
            }
        } catch (Exception e) {
            System.out.println("   ❌ AuthController failed: " + e.getMessage());
            System.out.println("   Exception type: " + e.getClass().getName());
            e.printStackTrace();
        }

        System.out.println("=== COMPLETE LOGIN DEBUG FINISHED ===");
    }

    @Test
    void testJwtTokenValidation() {
        System.out.println("=== TESTING JWT TOKEN VALIDATION ===");

        try {
            UserDetails userDetails = userDetailsService.loadUserByUsername("testlogin@example.com");
            String token = jwtUtil.generateToken(userDetails);

            System.out.println("Generated token: " + token);
            System.out.println("Extracted username: " + jwtUtil.extractUsername(token));
            System.out.println("Token expiration: " + jwtUtil.extractExpiration(token));
            System.out.println("Token validation: " + jwtUtil.validateToken(token, userDetails));

            // Test token expiration extraction
            System.out.println("Token is expired: " + jwtUtil.extractExpiration(token).before(new java.util.Date()));

        } catch (Exception e) {
            System.out.println("JWT validation test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
// File: src/test/java/Project/Banking/Application/EmailTest.java
package Project.Banking.Application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import jakarta.mail.internet.MimeMessage;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test") // Use test profile to avoid sending real emails
public class EmailTest {

    @Autowired
    private JavaMailSender mailSender;

    @Test
    void testMailSenderConfiguration() {
        assertThat(mailSender).isNotNull();

        // Test that we can create a message (without sending it)
        MimeMessage message = mailSender.createMimeMessage();
        assertThat(message).isNotNull();

        System.out.println("✅ Email configuration is correct");
    }
}
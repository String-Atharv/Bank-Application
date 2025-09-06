package Project.Banking.Application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void testDatabaseConnection() throws SQLException {
        assertThat(dataSource).isNotNull();

        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection).isNotNull();
            assertThat(connection.isValid(1000)).isTrue();
            System.out.println("✅ Database connection successful!");
        }
    }

    @Test
    void testDatabaseName() {
        String databaseName = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
        assertThat(databaseName).isEqualTo("bank_db");
        System.out.println("✅ Connected to database: " + databaseName);
    }

    @Test
    void testDatabaseTables() {
        // Test if we can query the database schema
        Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'bank_db'",
                Integer.class
        );
        assertThat(tableCount).isGreaterThan(0);
        System.out.println("✅ Database contains tables: " + tableCount);
    }
}
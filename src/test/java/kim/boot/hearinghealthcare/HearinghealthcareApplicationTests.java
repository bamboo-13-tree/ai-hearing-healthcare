package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.jpa.hibernate.ddl-auto=validate",
                "spring.jpa.open-in-view=false",
                "spring.sql.init.mode=never"
        })
class HearinghealthcareApplicationTests {

    private static final String TEST_DB_URL =
            "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String TEST_DB_USERNAME = "HEARINGHEALTHCARE_TEST";

    @DynamicPropertySource
    static void configureTestDataSource(DynamicPropertyRegistry registry) {
        String password = System.getenv("HEARING_TEST_DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "HEARING_TEST_DB_PASSWORD must be set for the test-only Oracle schema");
        }

        registry.add("spring.datasource.url", () -> TEST_DB_URL);
        registry.add("spring.datasource.username", () -> TEST_DB_USERNAME);
        registry.add("spring.datasource.password", () -> password);
        registry.add("spring.datasource.driver-class-name", () -> "oracle.jdbc.OracleDriver");
    }

    @Autowired
    private DataSource dataSource;

    @Test
    void contextLoadsOnlyWithApprovedTestSchema() throws Exception {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement("""
                        SELECT USER,
                               SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA'),
                               SYS_CONTEXT('USERENV', 'CON_NAME')
                        FROM DUAL
                        """);
                ResultSet result = statement.executeQuery()) {
            assertTrue(result.next());
            assertEquals(TEST_DB_USERNAME, result.getString(1));
            assertEquals(TEST_DB_USERNAME, result.getString(2));
            assertEquals("FREEPDB1", result.getString(3));
        }
    }

}

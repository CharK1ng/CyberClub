package org.cyberclub;

import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

class PostgresIntegrationTest {
    @Test
    @EnabledIfEnvironmentVariable(named = "CYBERCLUB_TEST_DB_URL", matches = "jdbc:postgresql:.+")
    void postgresPersistenceAndConstraints() throws SQLException {
        PostgresChecks.run();
    }
}


package Tests;

import Database.DatabaseManager;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseManagerTest {

    @Test
    public void testDatabaseInitialization() {

        DatabaseManager.initializeDatabase();

        assertDoesNotThrow(() -> {

            try (Connection connection =
                         DatabaseManager.connect();
                 Statement statement =
                         connection.createStatement();
                 ResultSet result = statement.executeQuery(
                         "SELECT name FROM sqlite_master "
                                 + "WHERE type='table' "
                                 + "AND name='game_save'"
                 )) {

                assertTrue(
                        result.next(),
                        "The game_save table should exist."
                );
            }
        });
    }

    @Test
    public void testDatabaseConnection() {

        assertDoesNotThrow(() -> {

            try (Connection connection =
                         DatabaseManager.connect()) {

                assertNotNull(connection);
                assertFalse(connection.isClosed());
            }
        });
    }
}

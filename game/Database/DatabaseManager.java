
package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Paths;

public class DatabaseManager {

    private static final String DATABASE_PATH =
            Paths.get("eldoria.db").toAbsolutePath().toString();

    private static final String DATABASE_URL =
            "jdbc:sqlite:" + DATABASE_PATH;

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DATABASE_URL);
    }

    public static void initializeDatabase() {

        String createSaveTable =
                "CREATE TABLE IF NOT EXISTS game_save ("
                        + "id INTEGER PRIMARY KEY, "
                        + "current_chapter INTEGER NOT NULL, "
                        + "current_location TEXT NOT NULL, "
                        + "gold INTEGER NOT NULL"
                        + ")";
        String createCharacterTable =
                "CREATE TABLE IF NOT EXISTS character_save ("
                        + "name TEXT PRIMARY KEY, "
                        + "character_type TEXT NOT NULL, "
                        + "hp INTEGER NOT NULL, "
                        + "level INTEGER NOT NULL, "
                        + "experience INTEGER NOT NULL, "
                        + "experience_to_next_level INTEGER NOT NULL, "
                        + "ammo INTEGER NOT NULL DEFAULT -1, "
                        + "meds INTEGER NOT NULL DEFAULT -1"
                        + ")";

        String createChapterTable =
                "CREATE TABLE IF NOT EXISTS chapter_save ("
                        + "chapter_number INTEGER PRIMARY KEY, "
                        + "unlocked INTEGER NOT NULL, "
                        + "completed INTEGER NOT NULL"
                        + ")";

        String createBountyTable =
                "CREATE TABLE IF NOT EXISTS bounty_save ("
                        + "chapter_number INTEGER NOT NULL, "
                        + "bounty_name TEXT NOT NULL, "
                        + "current_progress INTEGER NOT NULL, "
                        + "completed INTEGER NOT NULL, "
                        + "rewards_claimed INTEGER NOT NULL, "
                        + "unlocked INTEGER NOT NULL, "
                        + "first_completion_recorded INTEGER NOT NULL, "
                        + "repeatable_enabled INTEGER NOT NULL, "
                        + "PRIMARY KEY (chapter_number, bounty_name)"
                        + ")";


        System.out.println("Database location: " + DATABASE_PATH);

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {

            statement.execute(createSaveTable);
            statement.execute(createCharacterTable);
            statement.execute(createChapterTable);
            statement.execute(createBountyTable);

            System.out.println(
                    "Database tables initialized successfully!"
            );

        } catch (SQLException e) {

            System.out.println(
                    "Database initialization failed: " + e.getMessage()
            );
        }
    }

    public static void checkTables() {

        String sql =
                "SELECT name FROM sqlite_master "
                        + "WHERE type = 'table'";

        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             java.sql.ResultSet result = statement.executeQuery(sql)) {

            System.out.println("=== DATABASE TABLES ===");

            while (result.next()) {
                System.out.println(result.getString("name"));
            }

        } catch (SQLException e) {
            System.out.println("Table check failed: " + e.getMessage());
        }
    }
}

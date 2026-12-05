
package Tests;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseTest {

    public static void main(String[] args) {

        try {
            Connection connection =
                    DriverManager.getConnection(
                            "jdbc:sqlite:eldoria.db"
                    );

            System.out.println(
                    "SQLite database connected successfully!"
            );

            connection.close();

        } catch (SQLException e) {

            System.out.println(
                    "Database connection failed: "
                            + e.getMessage()
            );
        }
    }
}

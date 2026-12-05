
package Tests;

import Database.DatabaseManager;
import Database.SaveGameDAO;
import Engine.Party;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class SaveGameDAOTest {

    private SaveGameDAO saveDAO;
    private Party party;

    @BeforeEach
    public void setUp() {

        DatabaseManager.initializeDatabase();

        saveDAO = new SaveGameDAO();
        party = new Party();
    }

    @Test
    public void testSaveGameSuccessfully() {

        boolean saved = saveDAO.saveGame(
                2,
                "Blighted Forest",
                250,
                party
        );

        assertTrue(saved);
    }

    @Test
    public void testSavedDataExistsInDatabase() throws Exception {

        saveDAO.saveGame(2, "Blighted Forest", 250, party);

        try (Connection connection = DatabaseManager.connect();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT * FROM game_save WHERE id = 1"
             )) {

            assertTrue(result.next());

            assertEquals(2, result.getInt("current_chapter"));
            assertEquals(
                    "Blighted Forest",
                    result.getString("current_location")
            );
            assertEquals(250, result.getInt("gold"));
        }
    }

    @Test
    public void testSaveGameRejectsInvalidData() {

        assertFalse(saveDAO.saveGame(
                0, "Blighted Forest", 250, party
        ));

        assertFalse(saveDAO.saveGame(
                2, "", 250, party
        ));

        assertFalse(saveDAO.saveGame(
                2, "Blighted Forest", -1, party
        ));

        assertFalse(saveDAO.saveGame(
                2, "Blighted Forest", 250, null
        ));
    }

    @Test
    public void testSavingAgainUpdatesExistingSave() throws Exception {

        saveDAO.saveGame(1, "Oasis Town", 100, party);

        saveDAO.saveGame(2, "Blighted Forest", 250, party);

        try (Connection connection = DatabaseManager.connect();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT * FROM game_save WHERE id = 1"
             )) {

            assertTrue(result.next());

            assertEquals(2, result.getInt("current_chapter"));
            assertEquals(250, result.getInt("gold"));
        }
    }
}

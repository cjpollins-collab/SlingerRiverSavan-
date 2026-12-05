
package Tests;

import Database.DatabaseManager;
import Database.LoadGameDAO;
import Database.SaveGameDAO;
import Engine.Party;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LoadGameDAOTest {
    private Party party;
    private SaveGameDAO saveDAO;
    private LoadGameDAO loadDAO;

    @BeforeEach
    public void setUp() {
        party = new Party();

        DatabaseManager.initializeDatabase();

        saveDAO = new SaveGameDAO();
        loadDAO = new LoadGameDAO();

        saveDAO.saveGame(2, "Blighted Forest", 250, party);
    }

    @Test
    public void testLoadSavedChapterAndGold() {

        int[] data = loadDAO.loadGame();

        assertNotNull(data);
        assertEquals(2, data[0]);
        assertEquals(250, data[1]);
    }

    @Test
    public void testLoadSavedLocation() {

        String location = loadDAO.loadLocation();

        assertEquals("Blighted Forest", location);
    }

    @Test
    public void testLoadReturnsNullWhenNoSaveExists() {

        try (java.sql.Connection connection =
                     DatabaseManager.connect();
             java.sql.Statement statement =
                     connection.createStatement()) {

            statement.executeUpdate(
                    "DELETE FROM game_save WHERE id = 1"
            );

        } catch (java.sql.SQLException e) {

            fail("Could not clear test save: " + e.getMessage());
        }

        assertNull(loadDAO.loadGame());
        assertNull(loadDAO.loadLocation());
    }
}

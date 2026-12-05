
package Tests;

import World.Map;
import World.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MapTest {

    @Test
    public void testNewMapStartsWithNoLocations() {
        Map map = new Map();

        assertTrue(map.getLocations().isEmpty());
        assertNull(map.getCurrentLocation());
    }

    @Test
    public void testAddingFirstLocationSetsCurrentLocation() {
        Map map = new Map();
        Location village = new Location(
                "Eldoria Village",
                "A peaceful village.",
                true
        );

        map.addLocation(village);

        assertEquals(village, map.getCurrentLocation());
        assertEquals(1, map.getLocations().size());
        assertTrue(village.isDiscovered());
    }

    @Test
    public void testAddingMultipleLocations() {
        Map map = new Map();

        Location village = new Location(
                "Eldoria Village", "A peaceful village.", true
        );

        Location forest = new Location(
                "Blighted Forest", "A corrupted forest.", false
        );

        map.addLocation(village);
        map.addLocation(forest);

        assertEquals(2, map.getLocations().size());
        assertEquals(village, map.getCurrentLocation());
        assertFalse(forest.isDiscovered());
    }

    @Test
    public void testAddingNullLocationDoesNothing() {
        Map map = new Map();

        map.addLocation(null);

        assertTrue(map.getLocations().isEmpty());
        assertNull(map.getCurrentLocation());
    }

    @Test
    public void testDuplicateLocationIsNotAdded() {
        Map map = new Map();

        Location first = new Location(
                "Eldoria Village", "First description.", true
        );

        Location duplicate = new Location(
                "Eldoria Village", "Second description.", false
        );

        map.addLocation(first);
        map.addLocation(duplicate);

        assertEquals(1, map.getLocations().size());
        assertEquals(first, map.getCurrentLocation());
    }

    @Test
    public void testDuplicateLocationIgnoresLetterCase() {
        Map map = new Map();

        Location first = new Location(
                "Eldoria Village", "A peaceful village.", true
        );

        Location duplicate = new Location(
                "eldoria village", "Another description.", false
        );

        map.addLocation(first);
        map.addLocation(duplicate);

        assertEquals(1, map.getLocations().size());
    }

    @Test
    public void testTravelToAnotherLocation() {
        Map map = new Map();

        Location village = new Location(
                "Eldoria Village", "A peaceful village.", true
        );

        Location forest = new Location(
                "Blighted Forest", "A corrupted forest.", false
        );

        map.addLocation(village);
        map.addLocation(forest);

        assertTrue(map.travelTo("Blighted Forest"));
        assertEquals(forest, map.getCurrentLocation());
        assertTrue(forest.isDiscovered());
    }

    @Test
    public void testTravelIgnoresLetterCase() {
        Map map = new Map();

        Location village = new Location(
                "Eldoria Village", "A peaceful village.", true
        );

        map.addLocation(village);

        assertTrue(map.travelTo("eldoria village"));
        assertEquals(village, map.getCurrentLocation());
    }

    @Test
    public void testTravelToNullReturnsFalse() {
        Map map = new Map();

        assertFalse(map.travelTo(null));
        assertNull(map.getCurrentLocation());
    }

    @Test
    public void testTravelToNonexistentLocationReturnsFalse() {
        Map map = new Map();

        Location village = new Location(
                "Eldoria Village", "A peaceful village.", true
        );

        map.addLocation(village);

        assertFalse(map.travelTo("Unknown Castle"));
        assertEquals(village, map.getCurrentLocation());
    }

    @Test
    public void testGetLocationsCannotModifyMap() {
        Map map = new Map();

        map.addLocation(new Location(
                "Eldoria Village", "A peaceful village.", true
        ));

        List<Location> locations = map.getLocations();

        assertThrows(
                UnsupportedOperationException.class,
                () -> locations.add(new Location(
                        "Castle", "A large castle.", true
                ))
        );
    }

    @Test
    public void testLocationStartsUndiscovered() {
        Location location = new Location(
                "Blighted Forest", "A corrupted forest.", false
        );

        assertFalse(location.isDiscovered());
    }

    @Test
    public void testDiscoverLocation() {
        Location location = new Location(
                "Blighted Forest", "A corrupted forest.", false
        );

        location.discover();

        assertTrue(location.isDiscovered());
    }

    @Test
    public void testLocationConstructorRejectsEmptyName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Location("", "A description.", true)
        );
    }

    @Test
    public void testLocationConstructorRejectsNullName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Location(null, "A description.", true)
        );
    }

    @Test
    public void testLocationConstructorRejectsNullDescription() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Location("Castle", null, true)
        );
    }

    @Test
    public void testLocationInformation() {
        Location location = new Location(
                "Eldoria Village",
                "A peaceful village.",
                true
        );

        assertEquals("Eldoria Village", location.getName());
        assertEquals("A peaceful village.", location.getDescription());
        assertTrue(location.isSafeZone());
        assertFalse(location.isDiscovered());
    }

    @Test
    public void testLocationToStringBeforeAndAfterDiscovery() {
        Location location = new Location(
                "Blighted Forest",
                "A corrupted forest.",
                false
        );

        assertEquals("Blighted Forest", location.toString());

        location.discover();

        assertEquals(
                "Blighted Forest (Discovered)",
                location.toString()
        );
    }
}


package Tests;

import Engine.Party;
import Items.Inventory;
import characters.Gunner;
import characters.GameCharacter;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PartyTest {

    @Test
    public void testPartyCreation() {
        Party party = new Party();

        assertEquals(100, party.getGold());
        assertTrue(party.getMembers().isEmpty());
    }

    @Test
    public void testPartyHasInventory() {
        Party party = new Party();

        assertNotNull(party.getInventory());
        assertTrue(party.getInventory() instanceof Inventory);
    }

    @Test
    public void testSetGold() {
        Party party = new Party();

        party.setGold(250);

        assertEquals(250, party.getGold());
    }

    @Test
    public void testSetNegativeGold() {
        Party party = new Party();

        party.setGold(-50);

        assertEquals(100, party.getGold());
    }

    @Test
    public void testAddGold() {
        Party party = new Party();

        party.addGold(50);

        assertEquals(150, party.getGold());
    }

    @Test
    public void testAddNegativeGold() {
        Party party = new Party();

        party.addGold(-50);

        assertEquals(100, party.getGold());
    }

    @Test
    public void testSpendGold() {
        Party party = new Party();

        assertTrue(party.spendGold(40));
        assertEquals(60, party.getGold());
    }

    @Test
    public void testSpendMoreGoldThanAvailable() {
        Party party = new Party();

        assertFalse(party.spendGold(150));
        assertEquals(100, party.getGold());
    }

    @Test
    public void testSpendNegativeGold() {
        Party party = new Party();

        assertFalse(party.spendGold(-20));
        assertEquals(100, party.getGold());
    }

    @Test
    public void testAddMember() {
        Party party = new Party();
        Gunner gunner = new Gunner("Lucky");

        assertTrue(party.addMember(gunner));
        assertEquals(1, party.getMembers().size());
    }

    @Test
    public void testAddNullMember() {
        Party party = new Party();

        assertFalse(party.addMember(null));
        assertTrue(party.getMembers().isEmpty());
    }

    @Test
    public void testAddDuplicateMember() {
        Party party = new Party();
        Gunner gunner = new Gunner("Lucky");

        party.addMember(gunner);

        assertFalse(party.addMember(gunner));
        assertEquals(1, party.getMembers().size());
    }

    @Test
    public void testHasMember() {
        Party party = new Party();
        Gunner gunner = new Gunner("Lucky");

        party.addMember(gunner);

        assertTrue(party.hasMember("Lucky"));
    }

    @Test
    public void testHasMemberIgnoresCase() {
        Party party = new Party();
        Gunner gunner = new Gunner("Lucky");

        party.addMember(gunner);

        assertTrue(party.hasMember("lUcKy"));
    }

    @Test
    public void testHasMemberNotFound() {
        Party party = new Party();

        assertFalse(party.hasMember("Lucky"));
    }

    @Test
    public void testGetMembersCannotBeModified() {
        Party party = new Party();
        Gunner gunner = new Gunner("Lucky");

        party.addMember(gunner);

        List<GameCharacter> members = party.getMembers();

        assertThrows(
                UnsupportedOperationException.class,
                () -> members.add(new Gunner("Sasha"))
        );
    }

    @Test
    public void testPartyHasLivingMembers() {
        Party party = new Party();

        party.addMember(new Gunner("Lucky"));

        assertTrue(party.hasLivingMembers());
    }

    @Test
    public void testPartyWithNoMembersHasNoLivingMembers() {
        Party party = new Party();

        assertFalse(party.hasLivingMembers());
    }

    @Test
    public void testGetLivingMembers() {
        Party party = new Party();
        Gunner gunner = new Gunner("Lucky");

        party.addMember(gunner);

        List<GameCharacter> livingMembers = party.getLivingMembers();

        assertEquals(1, livingMembers.size());
        assertEquals("Lucky", livingMembers.get(0).getName());
    }

    @Test
    public void testGetLivingMembersExcludesKnockedOutCharacters() {
        Party party = new Party();
        Gunner gunner = new Gunner("Lucky");

        party.addMember(gunner);
        gunner.takeDamageIgnoringDefense(gunner.getHp());

        assertFalse(party.hasLivingMembers());
        assertTrue(party.getLivingMembers().isEmpty());
    }
}

package Console;

import Database.DatabaseManager;
import GUI.GameGUI;
import javax.swing.SwingUtilities;
import Items.Armor;
import Items.Potion;
import Items.Weapon;
import Items.WeaponEffect;
import World.Shop;
import characters.Gunner;
import characters.Shotgun;
import characters.TriggerHappy;
import characters.Sawbone;
import Engine.GameEngine;
import World.Chapter;
import World.Location;
import World.Bounty;

public class Main {
    public static void main(String[] args) {

            System.out.println("Starting Slinger River Savan...");

            Database.DatabaseManager.initializeDatabase();
        DatabaseManager.checkTables();

            System.out.println("Database initialization finished.");

        GameEngine game = new GameEngine();
        // Create the player's party.
        game.getParty().addMember(new Gunner("Lucky"));
        game.getParty().addMember(new Shotgun("Shotty"));
        game.getParty().addMember(new TriggerHappy("Goldy"));
        game.getParty().addMember(new Sawbone("Sasha"));

        // Create the starting locations.
        game.getGameMap().addLocation(
                new Location(
                        "Oasis Town",
                        "A peaceful village where adventurers prepare for their journeys.",
                        true
                )
        );

        game.getGameMap().addLocation(
                new Location(
                        "Dusted Deserts",
                        "A dark forest filled with dangerous creatures.",
                        false
                )
        );

        Location blightedForest = new Location(
                "Blighted Forest",
                "A corrupted forest filled with dangerous wildlife "
                        + "and Beastmaster Bandits.",
                false
        );

        blightedForest.lock();

        game.getGameMap().addLocation(blightedForest);


        // Create the first chapter and quest.
        Chapter firstChapter = new Chapter(
                1,
                "Dusted Deserts",
                "The influence of the big boss is all around."
        );


// ================= CHAPTER 2 =================

        Chapter secondChapter = new Chapter(
                2,
                "Blighted Forest",
                "Beyond Oasis Town lies a forest consumed by corruption. "
                        + "Wild animals have become hostile, and bandits "
                        + "have learned to use the creatures to their advantage."
        );

        Bounty firstQuest = new Bounty(
                "Bring in the Bandit",
                "Defeat the Bandit.",
                1,
                50,
                25, 1
        );

        Bounty secondQuest = new Bounty(
                "Bring in the Leader",
                "The leader has intel of where to find Daji, Bring them in.",
                1,75,100,3
        );

        Bounty rescueDaji = new Bounty(
                "Rescue Daji",
                "Find Daji and rescue him from the outlaws.",
                3,
                150,
                200,5
        );

// Chapter 2 Bounties
        // Chapter 2 Bounties
        Bounty clearTheForest = new Bounty(
                "Clear the Blighted Path",
                "Defeat the dangerous creatures blocking the forest trail.",
                3,
                125,
                75,
                1
        );

        Bounty huntTheBeastmaster = new Bounty(
                "Hunt the Beastmaster",
                "Find the bandit who commands the corrupted animals.",
                1,
                175,
                125,
                3
        );

        Bounty defeatTheAlpha = new Bounty(
                "The Corrupted Alpha",
                "Track down and defeat the powerful beast "
                        + "guarding the deepest part of the forest.",
                1,
                250,
                200,
                5
        );

        secondChapter.addBounty(clearTheForest);
        secondChapter.addBounty(huntTheBeastmaster);
        secondChapter.addBounty(defeatTheAlpha);




        Weapon kickback = new Weapon(
                "Kickback",
                "Doubles ability damage.",
                40, 0);
        kickback.addEffect(WeaponEffect.DOUBLE_ABILITY_DAMAGE);

        Weapon hellfire = new Weapon(
                "Hellfire",
                "Increases critical hit chance while burning enemies.",
                50, 5);
        hellfire.addEffect(WeaponEffect.BURN_ENEMY);
        hellfire.addEffect(WeaponEffect.INCREASE_CRITICAL_CHANCE);

        Weapon vampire = new Weapon(
                "Vampire",
                "Restores ammo after a kill.",
                60, 3);

        Potion healthPotion = new Potion(
                "Health Potion",
                "Restores 50 HP to a party member.",
                30,
                Potion.PotionType.HEALTH,
                50
        );

        Potion medicalPotion = new Potion(
                "Medical Supplies",
                "Restores Sawbone's medical supplies.",
                40,
                Potion.PotionType.MEDICAL,
                1
        );



        firstChapter.addBounty(firstQuest);
        firstChapter.addBounty(secondQuest);
        firstChapter.addBounty(rescueDaji);
        Shop shop = game.getShop();
        Armor cloth = new Armor("Cloth","Allows user to tank more shots",15,20 );
        Weapon iron = new Weapon("Big Iron", "Adds a ton of Damage",40,30);
        shop.addStock(cloth);
        shop.addStock(kickback);
        shop.addStock(hellfire);
        shop.addStock(vampire);
        shop.addStock(iron);
        shop.addStock(healthPotion);
        shop.addStock(medicalPotion);
// Add items to the shop here.


        game.addChapter(firstChapter);
        // Add Chapter 2 to the game
        game.addChapter(secondChapter);

        // Start the Swing GUI.
        SwingUtilities.invokeLater(() -> {
            GameGUI gui = new GameGUI(game);
            gui.start();
        });

    }
}
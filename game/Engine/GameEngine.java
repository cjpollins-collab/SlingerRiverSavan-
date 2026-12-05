package Engine;
import Database.SaveGameDAO;
import Database.LoadGameDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import characters.*;
import World.Chapter;
import World.Map;
import World.Bounty;
import World.Location;
import World.Shop;
import Items.Potion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameEngine {

    private final SaveGameDAO saveDAO = new SaveGameDAO();
    private final LoadGameDAO loadDAO = new LoadGameDAO();
    private final Party party;
    private final Map gameMap;
    private final BattleSystem battleSystem;
    private final RewardManager rewardManager;
    private final List<Chapter> chapters;
    private Shop shop;
    private static final int RESTOCK_THRESHOLD = 10;
    private int restockProgress;


    private int currentChapterIndex;

    public GameEngine() {
        party = new Party();
        gameMap = new Map();
        battleSystem = new BattleSystem();
        rewardManager = new RewardManager();
        chapters = new ArrayList<>();
        currentChapterIndex = 0;
        shop = new Shop("Oasis Town General Store");

// Health supplies
        shop.addStock(new Potion(
                "Small Health Potion",
                "Restores 50 HP to one party member.",
                40,
                Potion.PotionType.HEALTH,
                50
        ));

        shop.addStock(new Potion(
                "Large Health Potion",
                "Restores 100 HP to one party member.",
                75,
                Potion.PotionType.HEALTH,
                100
        ));

// Medical supplies
        shop.addStock(new Potion(
                "Medical Supplies",
                "Restores Sawbone's medical supplies.",
                60,
                Potion.PotionType.MEDICAL,
                1
        ));
    }

    public Party getParty() {

        return party;
    }

    public Map getGameMap() {

        return gameMap;
    }
    public Shop getShop() {

        return shop;
    }

    public Location getCurrentLocation() {
        return gameMap.getCurrentLocation();
    }

    public Chapter getCurrentChapter() {
        if (currentChapterIndex < 0
                || currentChapterIndex >= chapters.size()) {
            return null;
        }

        return chapters.get(currentChapterIndex);
    }
    public List<Chapter> getChapters() {
        return Collections.unmodifiableList(chapters);
    }

    public void addChapter(Chapter chapter) {
        if (chapter != null) {
            chapters.add(chapter);

            // Unlock the first bounty when its chapter is unlocked.
            if (chapter.isUnlocked()
                    && !chapter.getBounty().isEmpty()) {
                chapter.getBounty().get(0).unlock();
            }
        }
    }

    // Interactive version: asks the player to choose each action.

    // Interactive battle against one enemy.
    public boolean startBattle(
            Enemy enemy,
            CombatActionProvider actions) {

        if (enemy == null) {
            System.out.println("Cannot start this battle.");
            return false;
        }

        List<Enemy> enemies = new ArrayList<>();
        enemies.add(enemy);

        return startBattle(enemies, actions);
    }

    // Interactive battle against multiple enemies.
    public boolean startBattle(
            List<Enemy> enemies,
            CombatActionProvider actions) {

        if (enemies == null) {
            System.out.println("Cannot start this battle.");
            return false;
        }


        // Remember which enemies were alive when battle started.
        List<Enemy> enemiesAliveAtStart = new ArrayList<>();

        for (Enemy enemy : enemies) {
            if (enemy != null && enemy.isAlive()) {
                enemiesAliveAtStart.add(enemy);
            }
        }

        boolean victory = battleSystem.startBattle(
                party, enemies, actions);

        return victory;
    }


    public boolean travelTo(String locationName) {
        return gameMap.travelTo(locationName);
    }

    private void recruitCompanion(GameCharacter character) {
        if (character != null
                && !party.hasMember(character.getName())) {
            party.addMember(character);
        }
    }


    public boolean completeCurrentChapter() {
        Chapter current = getCurrentChapter();

        if (current == null) {
            return false;
        }

        if (!current.completeChapter()) {
            System.out.println(
                    "Complete all chapter quests before proceeding."
            );
            return false;
        }


        // Recruit companions based on the completed chapter.
        switch (current.getChapterNumber()) {
            case 1:

                break;

            case 2:
                // Replace Medic with your actual support character class.
                // recruitCompanion(new Medic("Mara"));
                break;

            case 3:
                // Add another companion when you create their class.
                recruitCompanion(new Gunner("Rook"));
                // recruitCompanion(new SomeCharacter("Name"));
                break;

            default:
                break;
        }

        if (currentChapterIndex + 1 < chapters.size()) {

            // Move to the next chapter.
            currentChapterIndex++;

            Chapter nextChapter = chapters.get(currentChapterIndex);
            nextChapter.unlock();

            // Unlock Blighted Forest when Chapter 2 starts.
            if (nextChapter.getChapterNumber() == 2) {

                for (Location location : gameMap.getLocations()) {

                    if (location.getName().equalsIgnoreCase(
                            "Blighted Forest")) {

                        location.unlock();
                        break;
                    }
                }

                System.out.println(
                        "Blighted Forest is now accessible!"
                );
            }

            // Unlock the first bounty in the new chapter.
            if (!nextChapter.getBounty().isEmpty()) {
                nextChapter.getBounty().get(0).unlock();
            }

            System.out.println("The next chapter has been unlocked!");

        } else {
            System.out.println("You completed the campaign!");
        }

        return true;
    }



    public boolean addBountyProgress(String bountyName, int amount) {

        if (bountyName == null || amount <= 0) {
            return false;
        }

        Chapter current = getCurrentChapter();

        if (current == null) {
            return false;
        }

        List<Bounty> bounties = current.getBounty();

        for (int i = 0; i < bounties.size(); i++) {

            Bounty bounty = bounties.get(i);

            if (!bounty.getName().equalsIgnoreCase(bountyName)) {
                continue;
            }

            if (!bounty.isUnlocked() || bounty.isCompleted()) {
                return false;
            }

            boolean firstCompletion = !bounty.hasFirstCompletion();

            bounty.addProgress(amount);

            if (bounty.isCompleted()) {

                System.out.println(
                        "Bounty completed: " + bounty.getName()
                );

                awardRestockPoints(bounty);

                if (firstCompletion) {

                    // Rescue Daji after completing Chapter 1's final bounty.
                    if (bounty.getName().equalsIgnoreCase("Rescue Daji")) {

                        System.out.println("You rescued Daji!");

                        recruitCompanion(new Daji("Daji"));
                    }

                    // Unlock the next bounty in the current chapter.
                    if (i + 1 < bounties.size()) {
                        bounties.get(i + 1).unlock();
                    }

                    // Check whether every chapter bounty is complete.
                    boolean allCompleted = true;

                    for (Bounty chapterBounty : bounties) {
                        if (!chapterBounty.hasFirstCompletion()) {
                            allCompleted = false;
                            break;
                        }
                    }

                    if (allCompleted) {
                        completeCurrentChapter();
                    }
                }
            }

            return true;
        }

        System.out.println("Bounty not found: " + bountyName);

        return false;
    }




    public void displayGameStatus() {
        Chapter current = getCurrentChapter();

        if (current != null) {
            current.displayChapter();
        } else {
            System.out.println("No chapter is currently available.");
        }

        party.displayParty();
        gameMap.displayMap();
    }


    public void displayBountyProgress(String bountyName) {
        for (Chapter chapter : chapters) {
            for (Bounty bounty : chapter.getBounty()) {
                if (bounty.getName().equalsIgnoreCase(bountyName)) {
                    System.out.println(
                            bounty.getName() + ": "
                                    + bounty.getCurrentProgress() + "/"
                                    + bounty.getRequiredProgress()
                    );
                    return;
                }
            }
        }

        System.out.println("Bounty not found: " + bountyName);
    }


    public boolean claimBountyRewards(String bountyName) {
        if (bountyName == null || bountyName.trim().isEmpty()) {
            return false;
        }

        for (Chapter chapter : chapters) {
            for (Bounty bounty : chapter.getBounty()) {

                if (bounty.getName().equalsIgnoreCase(bountyName)) {

                    if (!bounty.isCompleted()) {
                        System.out.println("This bounty is not completed yet.");
                        return false;
                    }

                    if (bounty.areRewardsClaimed()) {
                        System.out.println("You already claimed these rewards.");
                        return false;
                    }

                    if (!bounty.claimRewards()) {
                        return false;
                    }

                    rewardManager.awardBountyRewards(party, bounty);

// If replay has been unlocked, reset the bounty
// after the player collects its rewards.
                    bounty.prepareForReplay();

                    return true;
                }
            }
        }

        System.out.println("Bounty not found: " + bountyName);
        return false;
    }

    private void awardRestockPoints(Bounty bounty) {
        restockProgress += bounty.getRestockPoints();

        System.out.println(
                "Store restock progress: " +
                        restockProgress + "/" + RESTOCK_THRESHOLD
        );

        while (restockProgress >= RESTOCK_THRESHOLD) {
            shop.restock();
            restockProgress -= RESTOCK_THRESHOLD;
        }
    }


    public boolean saveGame() {

        Chapter current = getCurrentChapter();
        Location location = getCurrentLocation();

        if (current == null || location == null) {
            System.out.println(
                    "Cannot save game: chapter or location is missing."
            );
            return false;
        }

        boolean saved = saveDAO.saveGame(
                current.getChapterNumber(),
                location.getName(),
                party.getGold(),
                party
        );


        if (saved) {
            saveDAO.saveBountyProgress(chapters);
            System.out.println("Your adventure has been saved!");
        }

        return saved;
    }


    public boolean loadGame() {

        int[] savedData = loadDAO.loadGame();

        if (savedData == null) {
            System.out.println("No saved game was found.");
            return false;
        }

        int savedChapter = savedData[0];
        int savedGold = savedData[1];
        String savedLocation = loadDAO.loadLocation();

        System.out.println("===== LOADED SAVE DATA =====");
        System.out.println("Chapter: " + savedChapter);
        System.out.println("Location: " + savedLocation);
        System.out.println("Gold: " + savedGold);
        System.out.println("============================");

        if (savedLocation == null) {
            System.out.println("Saved location could not be loaded.");
            return false;
        }

        Chapter chapterToLoad = null;

        for (Chapter chapter : chapters) {

            if (chapter.getChapterNumber() == savedChapter) {
                chapterToLoad = chapter;
                break;
            }
        }

        if (chapterToLoad == null) {
            System.out.println("Saved chapter could not be found.");
            return false;
        }

        if (!gameMap.restoreLocation(savedLocation)) {
            System.out.println("Saved location could not be found.");
            return false;
        }

        currentChapterIndex = chapters.indexOf(chapterToLoad);

        chapterToLoad.unlock();

        party.setGold(savedGold);

        if (!loadDAO.loadParty(party)) {
            System.out.println("Warning: Party data could not be fully restored.");
        }

        if (!loadDAO.loadBountyProgress(chapters)) {
            System.out.println("Warning: Bounty progress could not be fully restored.");
        }

        System.out.println("===== CURRENT GAME DATA =====");
        System.out.println("Current Chapter: " + getCurrentChapter().getChapterNumber());
        System.out.println("Current Location: " + getCurrentLocation().getName());
        System.out.println("Current Gold: " + party.getGold());
        System.out.println("=============================");

        System.out.println("Your adventure has been restored!");

        return true;
    }
}
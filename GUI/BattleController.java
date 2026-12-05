
package GUI;

import Engine.GameEngine;
import Engine.Party;
import Engine.RewardManager;
import characters.*;
import Items.Item;
import Items.Potion;
import Items.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BattleController {

    private final GameEngine game;
    private final Party party;
    private final List<Enemy> enemies;
    private final String bountyName;
    private final List<GameCharacter> partyMembers;
    private final RewardManager rewardManager;
    private final Random random;

    private int currentMemberIndex;
    private int round;
    private boolean finished;
    private boolean victory;

    private final StringBuilder battleLog;

    public BattleController(GameEngine game, List<Enemy> enemies) {
        this(game, enemies, null);
    }

    public BattleController(
            GameEngine game,
            List<Enemy> enemies,
            String bountyName) {

        if (game == null || enemies == null || enemies.isEmpty()) {
            throw new IllegalArgumentException(
                    "A game and at least one enemy are required.");
        }

        this.game = game;
        this.party = game.getParty();
        this.bountyName = bountyName;
        this.enemies = new ArrayList<>();

        for (Enemy enemy : enemies) {
            if (enemy != null && enemy.isAlive()) {
                this.enemies.add(enemy);
            }
        }

        assignEnemyDisplayNames();

        if (this.enemies.isEmpty()) {
            throw new IllegalArgumentException(
                    "There must be at least one living enemy.");
        }

        this.partyMembers = new ArrayList<>(party.getMembers());
        this.rewardManager = new RewardManager();
        this.random = new Random();

        currentMemberIndex = 0;
        round = 1;
        finished = false;
        victory = false;

        battleLog = new StringBuilder();

        addLog("A battle begins!");
        addLog("Round 1 - Party Turn");

        skipDefeatedMembers();
        checkBattleEnd();
    }

    public GameCharacter getCurrentActor() {

        if (finished || currentMemberIndex >= partyMembers.size()) {
            return null;
        }

        return partyMembers.get(currentMemberIndex);
    }

    public List<Enemy> getEnemies() {
        return new ArrayList<>(enemies);
    }

    public List<GameCharacter> getPartyMembers() {
        return new ArrayList<>(partyMembers);
    }

    public int getRound() {
        return round;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isVictory() {
        return victory;
    }

    public String getBattleLog() {
        return battleLog.toString();
    }

    public boolean performAction(
            int action,
            Enemy enemyTarget,
            GameCharacter allyTarget) {

        if (finished) {
            return false;
        }

        GameCharacter actor = getCurrentActor();

        if (actor == null || !actor.isAlive()) {
            skipDefeatedMembers();
            return false;
        }

        boolean actionPerformed = false;

        if (action == 1) {

            if (!isValidEnemy(enemyTarget)) {
                return false;
            }

            int oldHealth = enemyTarget.getHp();

            actor.shootingGun(enemyTarget);

            int damage = oldHealth - enemyTarget.getHp();

            addLog(actor.getName() + " attacks "
                    + enemyTarget.getDisplayName() + " for "
                    + damage + " damage.");

            actionPerformed = true;

        } else if (action == 2) {

            if (actor instanceof Gunner) {

                if (!isValidEnemy(enemyTarget)) {
                    return false;
                }

                int oldHealth = enemyTarget.getHp();

                ((Gunner) actor).rapidFire(enemyTarget);

                int damage = oldHealth - enemyTarget.getHp();

                addLog(actor.getName() + " uses Rapid Fire for "
                        + damage + " damage.");

                actionPerformed = true;

            } else if (actor instanceof Shotgun) {

                if (!isValidEnemy(enemyTarget)) {
                    return false;
                }

                int oldHealth = enemyTarget.getHp();

                ((Shotgun) actor).PumpingShotgun(enemyTarget);

                int damage = oldHealth - enemyTarget.getHp();

                addLog(actor.getName() + " uses Pumping Shotgun for "
                        + damage + " damage.");

                actionPerformed = true;

            } else if (actor instanceof TriggerHappy) {

                if (!isValidEnemy(enemyTarget)) {
                    return false;
                }

                int oldHealth = enemyTarget.getHp();

                ((TriggerHappy) actor).sprayAndPray(enemyTarget);

                int damage = oldHealth - enemyTarget.getHp();

                addLog(actor.getName() + " uses Spray and Pray for "
                        + damage + " damage.");

                actionPerformed = true;

            } else if (actor instanceof Daji) {

                if (!isValidEnemy(enemyTarget)) {
                    return false;
                }

                int oldHealth = enemyTarget.getHp();

                ((Daji) actor).focusedShot(enemyTarget);

                int damage = oldHealth - enemyTarget.getHp();

                addLog(actor.getName() + " uses Focused Shot for "
                        + damage + " damage.");

                actionPerformed = true;

            } else if (actor instanceof Sawbone) {

                if (allyTarget == null || !allyTarget.isAlive()) {
                    return false;
                }

                int healed = ((Sawbone) actor).healAlly(allyTarget);

                addLog(actor.getName() + " heals "
                        + allyTarget.getName() + " for "
                        + healed + " HP.");

                actionPerformed = true;
            }


        } else if (action == 3) {

            if (actor instanceof Sawbone) {

                int healed = ((Sawbone) actor).groupHeal(
                        party.getLivingMembers()
                );

                addLog(actor.getName()
                        + " uses Group Heal. Total HP restored: "
                        + healed + ".");

                actionPerformed = true;

            } else if (actor instanceof Gunner) {

                ((Gunner) actor).reload();

                addLog(actor.getName() + " reloads.");

                actionPerformed = true;

            } else if (actor instanceof Shotgun) {

                ((Shotgun) actor).reload();

                addLog(actor.getName() + " reloads.");

                actionPerformed = true;

            } else if (actor instanceof TriggerHappy) {

                ((TriggerHappy) actor).reload();

                addLog(actor.getName() + " reloads.");

                actionPerformed = true;
            } else if (actor instanceof Daji) {

                ((Daji) actor).reload();

                addLog(actor.getName() + " reloads.");

                actionPerformed = true;

        }
        } else if (action == 4 && actor instanceof Sawbone) {

            ((Sawbone) actor).recoverMeds();

            addLog(actor.getName()
                    + " restores medical supplies.");

            actionPerformed = true;

        } else if (action == 5) {

            actor.setDodging(true);

            addLog(actor.getName() + " prepares to dodge.");

            actionPerformed = true;
        }

        if (!actionPerformed) {
            return false;
        }

        checkBattleEnd();

        if (!finished) {
            currentMemberIndex++;
            skipDefeatedMembers();
        }

        return true;
    }



    public Inventory getInventory() {
        return party.getInventory();
    }


    public boolean usePotion(int itemIndex, GameCharacter target) {

        GameCharacter actor = getCurrentActor();

        if (finished || actor == null
                || target == null || !target.isAlive()
                || !partyMembers.contains(target)) {
            return false;
        }

        Inventory inventory = party.getInventory();
        Item selectedItem = inventory.getItem(itemIndex);

        if (!(selectedItem instanceof Potion)) {
            return false;
        }

        String potionName = selectedItem.getName();

        boolean used = inventory.usePotion(itemIndex, target);

        if (!used) {
            return false;
        }

        addLog(actor.getName() + " uses " + potionName
                + " on " + target.getName() + ".");

        checkBattleEnd();

        if (!finished) {
            currentMemberIndex++;
            skipDefeatedMembers();
        }

        return true;
    }



    private void skipDefeatedMembers() {

        while (!finished
                && currentMemberIndex < partyMembers.size()
                && !partyMembers.get(currentMemberIndex).isAlive()) {

            currentMemberIndex++;
        }

        if (!finished && currentMemberIndex >= partyMembers.size()) {
            enemyTurn();
        }
    }

    private void enemyTurn() {

        if (finished) {
            return;
        }

        addLog("Enemy Turn");

        for (Enemy enemy : enemies) {

            if (!enemy.isAlive() || !party.hasLivingMembers()) {
                continue;
            }

            if (enemy.isBurning()) {

                int oldHealth = enemy.getHp();

                enemy.processBurn();

                int damage = oldHealth - enemy.getHp();

                addLog(enemy.getDisplayName() + " takes "
                        + damage + " burn damage.");
            }

            if (!enemy.isAlive()) {
                continue;
            }

            int numberOfAttacks = 1;

// Blighted Wolf attacks twice.
            if (enemy instanceof BlightedWolf) {
                numberOfAttacks = 2;
            }

            for (int i = 0; i < numberOfAttacks; i++) {

                List<GameCharacter> livingMembers =
                        party.getLivingMembers();

                if (livingMembers.isEmpty()) {
                    break;
                }

                // Randomly select a living party member for each attack.
                GameCharacter target = livingMembers.get(
                        random.nextInt(livingMembers.size())
                );

                int oldHealth = target.getHp();

                enemy.attackTarget(target);

                int damage = oldHealth - target.getHp();

                addLog(enemy.getName() + " attacks "
                        + target.getName() + " for "
                        + damage + " damage.");

                if (!target.isAlive()) {
                    addLog(target.getName() + " has been knocked down!");
                }
            }
        }

        checkBattleEnd();

        if (!finished) {
            round++;
            currentMemberIndex = 0;

            addLog("Round " + round + " - Party Turn");

            skipDefeatedMembers();
        }
    }

    private void assignEnemyDisplayNames() {
        java.util.Map<String, Integer> counts = new java.util.HashMap<>();

        for (Enemy enemy : enemies) {
            String name = enemy.getName();
            counts.put(name, counts.getOrDefault(name, 0) + 1);
        }

        java.util.Map<String, Integer> numbers = new java.util.HashMap<>();

        for (Enemy enemy : enemies) {
            String name = enemy.getName();

            if (counts.get(name) > 1) {
                int number = numbers.getOrDefault(name, 0) + 1;
                numbers.put(name, number);

                enemy.setDisplayName(name + " #" + number);
            } else {
                enemy.setDisplayName(name);
            }
        }
    }

    private void checkBattleEnd() {

        if (finished) {
            return;
        }

        if (!party.hasLivingMembers()) {

            finished = true;
            victory = false;

            addLog("Your party has been defeated!");

            return;
        }

        boolean livingEnemyFound = false;

        for (Enemy enemy : enemies) {
            if (enemy.isAlive()) {
                livingEnemyFound = true;
                break;
            }
        }

        if (!livingEnemyFound) {

            finished = true;
            victory = true;

            addLog("Victory! You defeated all enemies!");

            // Only progress the bounty that started this battle.
            if (bountyName != null) {

                int bountyProgress = 0;

                for (Enemy enemy : enemies) {

                    // CHAPTER 1 BOUNTIES
                    if (bountyName.equalsIgnoreCase(
                            "Bring in the Bandit")
                            && enemy instanceof Bandit) {

                        bountyProgress++;

                    } else if (bountyName.equalsIgnoreCase(
                            "Bring in the Leader")
                            && enemy instanceof BanditLeader) {

                        bountyProgress++;

                    } else if (bountyName.equalsIgnoreCase(
                            "Rescue Daji")) {

                        bountyProgress++;

                    }

                    // CHAPTER 2 BOUNTIES
                    else if (bountyName.equalsIgnoreCase(
                            "Clear the Blighted Path")
                            && enemy instanceof BlightedWolf) {

                        bountyProgress++;

                    } else if (bountyName.equalsIgnoreCase(
                            "Hunt the Beastmaster")
                            && enemy instanceof BeastmasterBandit) {

                        bountyProgress++;

                    } else if (bountyName.equalsIgnoreCase(
                            "The Corrupted Alpha")
                            && enemy instanceof CorruptedAlpha) {

                        bountyProgress++;
                    }
                }

                if (bountyProgress > 0) {

                    game.addBountyProgress(
                            bountyName, bountyProgress);

                    addLog(bountyName + " progress increased!");
                }
            }

            // Award normal battle rewards.
            for (Enemy enemy : enemies) {
                rewardManager.awardBattleRewards(party, enemy);
            }

            addLog("Battle rewards have been awarded.");
        }
    }

    private boolean isValidEnemy(Enemy enemy) {

        if (enemy == null || !enemy.isAlive()) {
            return false;
        }

        return enemies.contains(enemy);
    }

    private void addLog(String message) {
        battleLog.append(message).append("\n");
    }
}

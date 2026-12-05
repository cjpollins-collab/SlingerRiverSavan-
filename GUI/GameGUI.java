
package GUI;

import Items.Item;
import javax.swing.JOptionPane;
import Engine.GameEngine;
import World.Chapter;
import characters.GameCharacter;
import characters.Enemy;
import java.util.List;
import World.Bounty;
import Items.Weapon;
import Items.Armor;
import Items.Potion;
import Items.Equipment;

import javax.swing.*;
import java.awt.*;

public class GameGUI {

    private final GameEngine game;

    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GamePanel gamePanel;
    private WorldMapPanel worldMapPanel;
    private JPanel battleContainer;
    private String battleReturnScreen = "MAP";
    private ShopPanel shopPanel;

    // Store the screens so we can refresh them.
    private JTextArea gameStatus;
    private PartyPanel partyPanel;
    private BountyPanel bountyPanel;
    private JButton bountyButton;
    private JButton restButton;
    private JButton shopButton;

    public GameGUI(GameEngine game) {
        this.game = game;
    }


    public void start() {

        frame = new JFrame("Slinger River Savan");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 700);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Main Menu
        mainPanel.add(
                new MainMenuPanel(
                        () -> {
                            refreshGameScreen();
                            cardLayout.show(mainPanel, "GAME");
                        },
                        () -> {
                            boolean loaded = game.loadGame();

                            if (loaded) {
                                refreshAllScreens();

                                JOptionPane.showMessageDialog(
                                        frame,
                                        "Your saved adventure has been loaded!"
                                );

                                cardLayout.show(mainPanel, "GAME");

                            } else {
                                JOptionPane.showMessageDialog(
                                        frame,
                                        "No valid saved game was found."
                                );
                            }
                        },
                        () -> {
                            int choice = JOptionPane.showConfirmDialog(
                                    frame,
                                    "Are you sure you want to exit?",
                                    "Exit Game",
                                    JOptionPane.YES_NO_OPTION
                            );

                            if (choice == JOptionPane.YES_OPTION) {
                                System.exit(0);
                            }
                        }
                ),
                "MENU"
        );

        // Gameplay Screen
        gamePanel = new GamePanel(
                game,
                () -> {
                    refreshPartyScreen();
                    cardLayout.show(mainPanel, "PARTY");
                },
                () -> {
                    worldMapPanel.refreshMap();
                    cardLayout.show(mainPanel, "MAP");
                },
                () -> cardLayout.show(mainPanel, "MENU"),
                () -> {
                    bountyPanel.refreshBounties();
                    cardLayout.show(mainPanel, "BOUNTY");
                },
                this::restParty,
                this::visitShop
        );

        mainPanel.add(gamePanel, "GAME");

        // Other Screens
        mainPanel.add(createPartyScreen(), "PARTY");
        mainPanel.add(createWorldMapScreen(), "MAP");
        mainPanel.add(createBountyScreen(), "BOUNTY");
        mainPanel.add(createBattleScreen(), "BATTLE");
        mainPanel.add(createShopScreen(), "SHOP");

        // Display the Window
        frame.add(mainPanel);

        cardLayout.show(mainPanel, "MENU");

        frame.setVisible(true);
    }


    private JPanel createShopScreen() {

        shopPanel = new ShopPanel(
                game,
                () -> buySelectedShopItem(),
                () -> {
                    refreshGameScreen();
                    cardLayout.show(mainPanel, "GAME");
                }
        );

        return shopPanel;
    }

    private void updateLocationButtons() {
        if (game.getCurrentLocation() == null) {
            bountyButton.setVisible(false);
            restButton.setVisible(false);
            shopButton.setVisible(false);
            return;
        }

        boolean safeZone = game.getCurrentLocation().isSafeZone();

        bountyButton.setVisible(!safeZone);
        restButton.setVisible(safeZone);
        shopButton.setVisible(safeZone);
    }


    private void visitShop() {

        if (game.getCurrentLocation() == null
                || !game.getCurrentLocation().isSafeZone()) {
            return;
        }

        refreshShopScreen();

        cardLayout.show(mainPanel, "SHOP");
    }

    private void buySelectedShopItem() {

        int stockIndex = shopPanel.getSelectedIndex();

        if (stockIndex == -1) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Please select an item first."
            );
            return;
        }

        List<Item> stock = game.getShop().getStock();

        if (stockIndex >= stock.size()) {
            return;
        }

        Item purchasedItem = stock.get(stockIndex);

        boolean purchased = game.getShop().buyItem(
                stockIndex,
                game.getParty()
        );

        if (!purchased) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Purchase failed!\n"
                            + "Check your gold and inventory space."
            );

            refreshShopScreen();
            return;
        }

        // Equip weapons.
        if (purchasedItem instanceof Weapon) {

            equipPurchasedWeapon((Weapon) purchasedItem);
        }

        // Equip armor.
        else if (purchasedItem instanceof Armor) {

            equipPurchasedArmor((Armor) purchasedItem);
        }

        // Other items stay in inventory.
        else {

            JOptionPane.showMessageDialog(
                    frame,
                    purchasedItem.getName()
                            + " added to your inventory!"
            );
        }

        refreshShopScreen();
        refreshGameScreen();
        refreshPartyScreen();
    }


    private void equipPurchasedWeapon(Weapon weapon) {

        List<GameCharacter> members =
                game.getParty().getMembers();

        String[] choices = new String[members.size()];

        for (int i = 0; i < members.size(); i++) {
            choices[i] = members.get(i).getName();
        }

        String selected = (String) JOptionPane.showInputDialog(
                frame,
                "Who should equip " + weapon.getName() + "?",
                "Equip Weapon",
                JOptionPane.PLAIN_MESSAGE,
                null,
                choices,
                choices.length > 0 ? choices[0] : null
        );

        if (selected == null) {
            JOptionPane.showMessageDialog(
                    frame,
                    weapon.getName() + " was kept in your inventory."
            );
            return;
        }

        for (GameCharacter member : members) {

            if (member.getName().equals(selected)) {

                Equipment equipment = member.getEquipment();

                Weapon oldWeapon = equipment.getEquippedWeapon();

                if (equipment.equipWeapon(weapon)) {

                    game.getParty().getInventory().removeItem(weapon);

                    if (oldWeapon != null) {
                        game.getParty().getInventory().addItem(oldWeapon);
                    }

                    JOptionPane.showMessageDialog(
                            frame,
                            weapon.getName() + " equipped by "
                                    + member.getName() + "!"
                    );
                }

                return;
            }
        }
    }


    private void equipPurchasedArmor(Armor armor) {

        List<GameCharacter> members =
                game.getParty().getMembers();

        String[] choices = new String[members.size()];

        for (int i = 0; i < members.size(); i++) {
            choices[i] = members.get(i).getName();
        }

        String selected = (String) JOptionPane.showInputDialog(
                frame,
                "Who should equip " + armor.getName() + "?",
                "Equip Armor",
                JOptionPane.PLAIN_MESSAGE,
                null,
                choices,
                choices.length > 0 ? choices[0] : null
        );

        if (selected == null) {
            JOptionPane.showMessageDialog(
                    frame,
                    armor.getName() + " was kept in your inventory."
            );
            return;
        }

        for (GameCharacter member : members) {

            if (member.getName().equals(selected)) {

                Equipment equipment = member.getEquipment();

                Armor oldArmor = equipment.getEquippedArmor();

                if (equipment.equipArmor(armor)) {

                    game.getParty().getInventory().removeItem(armor);

                    if (oldArmor != null) {
                        game.getParty().getInventory().addItem(oldArmor);
                    }

                    JOptionPane.showMessageDialog(
                            frame,
                            armor.getName() + " equipped by "
                                    + member.getName() + "!"
                    );
                }

                return;
            }
        }
    }




    // ================= PARTY SCREEN =================

    private void restParty() {

        for (GameCharacter member : game.getParty().getMembers()) {
            member.restoreFullHealth();
        }

        JOptionPane.showMessageDialog(
                frame,
                "Your party has rested!\nAll members have recovered their health."
        );

        refreshGameScreen();
        refreshPartyScreen();
    }

    private JPanel createPartyScreen() {

        JPanel panel = new JPanel(new BorderLayout());

        // Create the party information screen.
        partyPanel = new PartyPanel(game);

        panel.add(partyPanel, BorderLayout.CENTER);

        // Back button.
        JButton backButton = new JButton("BACK");

        styleButton(backButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(35, 25, 20));

        bottomPanel.add(backButton);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        backButton.addActionListener(e -> {
            refreshGameScreen();
            cardLayout.show(mainPanel, "GAME");
        });

        return panel;

    }
    public void launchBattle(List<Enemy> enemies, String returnScreen) {
        if (!hasLivingPartyMember()) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Your entire party has been defeated!\n"
                            + "You cannot start another encounter."
            );
            cardLayout.show(mainPanel, returnScreen);
            return;
        }
        battleReturnScreen = returnScreen;

        battleContainer.removeAll();

        BattlePanel battlePanel = new BattlePanel(
                game,
                enemies,
                () -> {

                    refreshGameScreen();
                    refreshPartyScreen();
                    worldMapPanel.refreshMap();
                    bountyPanel.refreshBounties();

                    cardLayout.show(mainPanel, battleReturnScreen);
                }
        );

        battleContainer.add(battlePanel, BorderLayout.CENTER);

        battleContainer.revalidate();
        battleContainer.repaint();

        cardLayout.show(mainPanel, "BATTLE");
    }
    // ================= WORLD MAP SCREEN =================

    private JPanel createWorldMapScreen() {

        JPanel panel = new JPanel(new BorderLayout());

        worldMapPanel = new WorldMapPanel(
                game,
                this::startExplorationBattle
        );

        panel.add(worldMapPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("BACK");

        styleButton(backButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(35, 25, 20));

        bottomPanel.add(backButton);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        backButton.addActionListener(e -> {
            refreshGameScreen();
            cardLayout.show(mainPanel, "GAME");
        });

        return panel;
    }

    private JPanel createBountyScreen() {
        JPanel panel = new JPanel(new BorderLayout());

        bountyPanel = new BountyPanel(
                game,
                this::startBountyBattle
        );
        panel.add(bountyPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("BACK");
        styleButton(backButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(35, 25, 20));
        bottomPanel.add(backButton);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        backButton.addActionListener(e -> {
            refreshGameScreen();
            cardLayout.show(mainPanel, "GAME");
        });

        return panel;
    }

    // ================= BATTLE SCREEN =================

    private JPanel createBattleScreen() {

        battleContainer = new JPanel(new BorderLayout());
        battleContainer.setBackground(new Color(40, 35, 30));

        JLabel message = new JLabel(
                "Choose an encounter to begin.",
                SwingConstants.CENTER
        );

        message.setForeground(Color.WHITE);
        message.setFont(new Font("Serif", Font.BOLD, 24));

        battleContainer.add(message, BorderLayout.CENTER);

        return battleContainer;
    }

    // ================= REFRESH METHODS =================
    private void refreshAllScreens() {
        refreshGameScreen();
        partyPanel.refreshParty();
        worldMapPanel.refreshMap();
        bountyPanel.refreshBounties();
    }

    private void refreshGameScreen() {
        gamePanel.refreshGameScreen();
    }

    private void refreshPartyScreen() {
        partyPanel.refreshParty();
    }

    private void refreshShopScreen() {
        shopPanel.refreshShopScreen();
    }

    // ================= BUTTON STYLE =================

    private void styleButton(JButton button) {

        button.setFont(new Font("Serif", Font.BOLD, 18));
        button.setBackground(new Color(120, 75, 40));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        button.setPreferredSize(new Dimension(220, 50));
    }

    private boolean hasLivingPartyMember() {

        for (GameCharacter member : game.getParty().getMembers()) {
            if (member.isAlive()) {
                return true;
            }
        }

        return false;
    }

    private void startExplorationBattle(World.Location location) {

        if (location == null || location.isSafeZone()) {
            return;
        }

        // Stop if the entire party is defeated.
        if (!hasLivingPartyMember()) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Your entire party has been defeated!\n"
                            + "You cannot start another encounter."
            );

            cardLayout.show(mainPanel, "MAP");
            return;
        }

        List<Enemy> enemies = new java.util.ArrayList<>();

        // Dusted Deserts encounters
        if (location.getName().equalsIgnoreCase("Dusted Deserts")) {

            enemies.add(new characters.Bandit());
            enemies.add(new characters.Bandit());

        }

        // Blighted Forest encounters
        else if (location.getName().equalsIgnoreCase("Blighted Forest")) {

            enemies.add(new characters.BlightedWolf());
            enemies.add(new characters.BlightedWolf());

        }

        startBattle(enemies, "MAP");
    }

    private void startBattle(
            List<Enemy> enemies,
            String returnScreen) {

        startBattle(enemies, returnScreen, null);
    }
    private void startBattle(
            List<Enemy> enemies,
            String returnScreen,
            String bountyName) {

        if (!hasLivingPartyMember()) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Your entire party has been defeated!\n"
                            + "You cannot start another encounter."
            );

            cardLayout.show(mainPanel, returnScreen);
            return;
        }

        BattlePanel battlePanel = new BattlePanel(
                game,
                enemies,
                bountyName,
                () -> {
                    refreshAllScreens();
                    cardLayout.show(mainPanel, returnScreen);
                }
        );

        mainPanel.add(battlePanel, "BATTLE");

        cardLayout.show(mainPanel, "BATTLE");

        mainPanel.revalidate();
        mainPanel.repaint();
    }
    private void startBountyBattle(Bounty bounty) {
        if (bounty == null || game.getCurrentLocation() == null) {
            return;
        }

        String bountyName = bounty.getName();

        String requiredLocation;

        if (bountyName.equalsIgnoreCase("Bring in the Bandit")
                || bountyName.equalsIgnoreCase("Bring in the Leader")
                || bountyName.equalsIgnoreCase("Rescue Daji")) {

            requiredLocation = "Dusted Deserts";

        } else if (bountyName.equalsIgnoreCase("Clear the Blighted Path")
                || bountyName.equalsIgnoreCase("Hunt the Beastmaster")
                || bountyName.equalsIgnoreCase("The Corrupted Alpha")) {

            requiredLocation = "Blighted Forest";

        } else {
            return;
        }

        if (!game.getCurrentLocation().getName()
                .equalsIgnoreCase(requiredLocation)) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Travel to " + requiredLocation
                            + " to hunt this bounty."
            );

            return;
        }

        List<Enemy> enemies = new java.util.ArrayList<>();

        // ================= CHAPTER 1 =================

        if (bountyName.equalsIgnoreCase("Bring in the Bandit")) {

            enemies.add(new characters.Bandit());

        } else if (bountyName.equalsIgnoreCase("Bring in the Leader")) {

            enemies.add(new characters.BanditLeader());

        } else if (bountyName.equalsIgnoreCase("Rescue Daji")) {

            enemies.add(new characters.Bandit());
            enemies.add(new characters.Bandit());
            enemies.add(new characters.BanditLeader());

        }

        // ================= CHAPTER 2 =================

        else if (bountyName.equalsIgnoreCase("Clear the Blighted Path")) {

            enemies.add(new characters.BlightedWolf());
            enemies.add(new characters.BlightedWolf());
            enemies.add(new characters.BlightedWolf());

        } else if (bountyName.equalsIgnoreCase("Hunt the Beastmaster")) {

            enemies.add(new characters.BeastmasterBandit());

        } else if (bountyName.equalsIgnoreCase("The Corrupted Alpha")) {

            enemies.add(new characters.CorruptedAlpha());

        }

        if (enemies.isEmpty()) {

            JOptionPane.showMessageDialog(
                    frame,
                    "No enemies are configured for this bounty."
            );

            return;
        }

        startBattle(enemies, "BOUNTY", bountyName);
    }
}

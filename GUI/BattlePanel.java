
package GUI;

import Engine.GameEngine;
import characters.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import Items.Inventory;
import Items.Item;
import Items.Potion;
import java.util.ArrayList;

public class BattlePanel extends JPanel {

    private final BattleController controller;
    private final Runnable onBattleFinished;

    private JTextArea battleLog;
    private JPanel partyStatusPanel;
    private JPanel enemyStatusPanel;

    private JComboBox<Enemy> enemySelector;
    private JComboBox<GameCharacter> allySelector;

    private JLabel roundLabel;
    private JLabel currentActorLabel;
    private JButton shootButton;
    private JButton abilityButton;
    private JButton reloadButton;
    private JButton recoverButton;
    private JButton dodgeButton;
    private JButton potionButton;

    private boolean resultShown;

    public BattlePanel(
            GameEngine game,
            List<Enemy> enemies,
            Runnable onBattleFinished) {

        this(game, enemies, null, onBattleFinished);
    }

    public BattlePanel(
            GameEngine game,
            List<Enemy> enemies,
            String bountyName,
            Runnable onBattleFinished) {

        controller = new BattleController(game, enemies, bountyName);
        this.onBattleFinished = onBattleFinished;
        resultShown = false;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(40, 35, 30));
        setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        createTopPanel();
        createStatusPanel();
        createBattleLog();
        createActionPanel();

        refreshBattleScreen();
    }

    private void createTopPanel() {

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(40, 35, 30));

        JLabel title = new JLabel("BATTLE", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        roundLabel = new JLabel("Round 1", SwingConstants.CENTER);
        roundLabel.setFont(new Font("Serif", Font.BOLD, 18));
        roundLabel.setForeground(Color.WHITE);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(roundLabel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
    }

    private void createStatusPanel() {

        JPanel statusPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        statusPanel.setBackground(new Color(40, 35, 30));

        partyStatusPanel = new JPanel();
        partyStatusPanel.setLayout(new BoxLayout(
                partyStatusPanel, BoxLayout.Y_AXIS
        ));
        partyStatusPanel.setBackground(new Color(65, 55, 45));
        partyStatusPanel.setBorder(
                BorderFactory.createTitledBorder("YOUR PARTY")
        );

        enemyStatusPanel = new JPanel();
        enemyStatusPanel.setLayout(new BoxLayout(
                enemyStatusPanel, BoxLayout.Y_AXIS
        ));
        enemyStatusPanel.setBackground(new Color(65, 55, 45));
        enemyStatusPanel.setBorder(
                BorderFactory.createTitledBorder("ENEMIES")
        );

        statusPanel.add(new JScrollPane(partyStatusPanel));
        statusPanel.add(new JScrollPane(enemyStatusPanel));

        add(statusPanel, BorderLayout.CENTER);
    }

    private void createBattleLog() {

        battleLog = new JTextArea(10, 40);
        battleLog.setEditable(false);
        battleLog.setLineWrap(true);
        battleLog.setWrapStyleWord(true);
        battleLog.setFont(new Font("Monospaced", Font.PLAIN, 14));
        battleLog.setBackground(new Color(25, 25, 25));
        battleLog.setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(battleLog);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("BATTLE LOG")
        );

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(new Color(40, 35, 30));
        logPanel.add(scrollPane, BorderLayout.CENTER);

        add(logPanel, BorderLayout.SOUTH);
    }

    private void createActionPanel() {

        JPanel actionPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        actionPanel.setBackground(new Color(40, 35, 30));

        currentActorLabel = new JLabel("Current Turn:");
        currentActorLabel.setForeground(Color.WHITE);
        currentActorLabel.setFont(new Font("Serif", Font.BOLD, 16));

        enemySelector = new JComboBox<>();
        allySelector = new JComboBox<>();

        shootButton = createButton("Shoot");
        abilityButton = createButton("Ability");
        reloadButton = createButton("Reload/Group Heal");
        recoverButton = createButton("Recover Meds");
        dodgeButton = createButton("Dodge");
        potionButton = createButton("Use Potion");

        shootButton.addActionListener(e ->
                performAction(1)
        );

        abilityButton.addActionListener(e ->
                performAction(2)
        );

        reloadButton.addActionListener(e ->
                performAction(3)
        );

        recoverButton.addActionListener(e ->
                performAction(4)
        );

        dodgeButton.addActionListener(e ->
                performAction(5)
        );

        potionButton.addActionListener(e -> usePotion());

        actionPanel.add(currentActorLabel);
        actionPanel.add(new JLabel(""));

        actionPanel.add(new JLabel("Enemy Target:"));
        actionPanel.add(enemySelector);

        actionPanel.add(new JLabel("Ally Target (Sawbone):"));
        actionPanel.add(allySelector);

        actionPanel.add(shootButton);
        actionPanel.add(abilityButton);

        actionPanel.add(reloadButton);
        actionPanel.add(recoverButton);

        actionPanel.add(dodgeButton);

        actionPanel.add(potionButton);

        for (Component component : actionPanel.getComponents()) {
            if (component instanceof JLabel) {
                ((JLabel) component).setForeground(Color.WHITE);
            }
        }

        add(actionPanel, BorderLayout.EAST);
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Serif", Font.BOLD, 15));
        button.setBackground(new Color(110, 75, 45));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        return button;
    }

    private void performAction(int action) {

        GameCharacter actor = controller.getCurrentActor();

        if (actor == null || controller.isFinished()) {
            return;
        }

        Enemy selectedEnemy =
                (Enemy) enemySelector.getSelectedItem();

        GameCharacter selectedAlly =
                (GameCharacter) allySelector.getSelectedItem();

        boolean successful = controller.performAction(
                action,
                selectedEnemy,
                selectedAlly
        );

        if (!successful) {
            JOptionPane.showMessageDialog(
                    this,
                    "That action could not be performed.",
                    "Invalid Action",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        refreshBattleScreen();
    }



    private void usePotion() {

        if (controller.isFinished()
                || controller.getCurrentActor() == null) {
            return;
        }

        Inventory inventory = controller.getInventory();

        List<Potion> potions = new ArrayList<>();

        for (Item item : inventory.getItems()) {
            if (item instanceof Potion) {
                potions.add((Potion) item);
            }
        }

        if (potions.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "You do not have any potions.",
                    "No Potions",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Potion selectedPotion = (Potion) JOptionPane.showInputDialog(
                this,
                "Choose a potion:",
                "Use Potion",
                JOptionPane.PLAIN_MESSAGE,
                null,
                potions.toArray(),
                potions.get(0)
        );

        if (selectedPotion == null) {
            return;
        }

        List<GameCharacter> livingMembers = new ArrayList<>();

        for (GameCharacter member : controller.getPartyMembers()) {
            if (member.isAlive()) {
                livingMembers.add(member);
            }
        }

        String[] targetNames = new String[livingMembers.size()];

        for (int i = 0; i < livingMembers.size(); i++) {
            GameCharacter member = livingMembers.get(i);

            targetNames[i] = member.getName()
                    + " (" + member.getHp()
                    + "/" + member.getMaxhp() + " HP)";
        }

        JComboBox<String> targetChoice =
                new JComboBox<>(targetNames);

        int choice = JOptionPane.showConfirmDialog(
                this,
                targetChoice,
                "Choose who receives the potion:",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        GameCharacter target =
                livingMembers.get(targetChoice.getSelectedIndex());

        int itemIndex =
                inventory.getItems().indexOf(selectedPotion);

        boolean successful =
                controller.usePotion(itemIndex, target);

        if (!successful) {
            JOptionPane.showMessageDialog(
                    this,
                    "The potion could not be used.",
                    "Potion Failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        refreshBattleScreen();
    }

    private void updateActionButtons(GameCharacter actor) {

        if (actor instanceof Daji) {

            shootButton.setText("Sniper Shot");
            abilityButton.setText("Focused Shot");
            reloadButton.setText("Reload");

        } else if (actor instanceof Gunner) {

            shootButton.setText("Shoot");
            abilityButton.setText("Rapid Fire");
            reloadButton.setText("Reload");

        } else if (actor instanceof Shotgun) {

            shootButton.setText("Shoot");
            abilityButton.setText("Pumping Shotgun");
            reloadButton.setText("Reload");

        } else if (actor instanceof TriggerHappy) {

            shootButton.setText("Shoot");
            abilityButton.setText("Spray and Pray");
            reloadButton.setText("Reload");

        } else if (actor instanceof Sawbone) {

            shootButton.setText("Shoot");
            abilityButton.setText("Heal Ally");
            reloadButton.setText("Group Heal");
        }

        recoverButton.setEnabled(actor instanceof Sawbone);

        boolean active = actor != null && actor.isAlive()
                && !controller.isFinished();

        shootButton.setEnabled(active);
        abilityButton.setEnabled(active);
        reloadButton.setEnabled(active);
        recoverButton.setEnabled(active && actor instanceof Sawbone);
        dodgeButton.setEnabled(active);
        potionButton.setEnabled(active);
    }

    private void refreshBattleScreen() {

        partyStatusPanel.removeAll();
        enemyStatusPanel.removeAll();

        enemySelector.removeAllItems();
        allySelector.removeAllItems();

        for (GameCharacter member : controller.getPartyMembers()) {

            JLabel memberLabel = new JLabel(
                    member.getName() + " - "
                            + member.getHp() + "/"
                            + member.getMaxhp() + " HP | "
                            + member.getAmmoStatus()
            );

            memberLabel.setForeground(
                    member.isAlive() ? Color.WHITE : Color.RED
            );

            partyStatusPanel.add(memberLabel);

            if (member.isAlive()) {
                allySelector.addItem(member);
            }
        }

        for (Enemy enemy : controller.getEnemies()) {

            JLabel enemyLabel = new JLabel(
                    enemy.getName() + " - "
                            + enemy.getHp() + "/"
                            + enemy.getMaxhp() + " HP"
            );

            enemyLabel.setForeground(
                    enemy.isAlive() ? Color.WHITE : Color.RED
            );

            enemyStatusPanel.add(enemyLabel);

            if (enemy.isAlive()) {
                enemySelector.addItem(enemy);
            }
        }

        roundLabel.setText("Round " + controller.getRound());

        GameCharacter actor = controller.getCurrentActor();
        updateActionButtons(actor);

        if (actor != null) {

            currentActorLabel.setText(
                    "Current Turn: " + actor.getName()
            );

        } else if (!controller.isFinished()) {

            currentActorLabel.setText("Enemy Turn");

        } else {

            currentActorLabel.setText("Battle Finished");
        }

        battleLog.setText(controller.getBattleLog());
        battleLog.setCaretPosition(battleLog.getDocument().getLength());

        partyStatusPanel.revalidate();
        partyStatusPanel.repaint();

        enemyStatusPanel.revalidate();
        enemyStatusPanel.repaint();

        if (controller.isFinished() && !resultShown) {

            resultShown = true;

            if (controller.isVictory()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Victory! Your party defeated the enemies!",
                        "Battle Won",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Your party has been defeated.",
                        "Battle Lost",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            if (onBattleFinished != null) {
                onBattleFinished.run();
            }
        }
    }
}


package GUI;

import Engine.GameEngine;
import Engine.Party;
import Items.*;
import characters.GameCharacter;

import javax.swing.*;
import java.awt.*;

public class PartyPanel extends JPanel {

    private final GameEngine game;
    private final JPanel characterPanel;
    private final JLabel goldLabel;

    public PartyPanel(GameEngine game) {

        this.game = game;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(35, 25, 20));

        // Screen title
        JLabel title = new JLabel("YOUR PARTY", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 32));
        title.setForeground(new Color(218, 165, 75));

        add(title, BorderLayout.NORTH);

        // Character information panel
        characterPanel = new JPanel();
        characterPanel.setLayout(new GridLayout(0, 1, 10, 10));
        characterPanel.setBackground(new Color(35, 25, 20));

        JScrollPane scrollPane = new JScrollPane(characterPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(35, 25, 20));

        add(scrollPane, BorderLayout.CENTER);

        // Bottom section
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(35, 25, 20));

        goldLabel = new JLabel();
        goldLabel.setForeground(Color.WHITE);
        goldLabel.setFont(new Font("Serif", Font.BOLD, 18));

        bottomPanel.add(goldLabel, BorderLayout.CENTER);

        JButton inventoryButton = new JButton("INVENTORY");

        inventoryButton.addActionListener(e -> openInventory());

        bottomPanel.add(inventoryButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        refreshParty();
    }

    public void refreshParty() {

        characterPanel.removeAll();

        Party party = game.getParty();

        for (GameCharacter member : party.getMembers()) {

            JPanel card = new JPanel(new BorderLayout(10, 10));
            card.setBackground(new Color(65, 45, 35));
            card.setBorder(
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
            );

            // Character name
            JLabel nameLabel = new JLabel(member.getName());
            nameLabel.setForeground(new Color(218, 165, 75));
            nameLabel.setFont(new Font("Serif", Font.BOLD, 22));

            // Character health
            JLabel healthLabel = new JLabel(
                    "HP: " + member.getHp() + " / " + member.getMaxhp()
            );
            healthLabel.setForeground(Color.WHITE);

            // Health bar
            JProgressBar healthBar = new JProgressBar(
                    0, member.getMaxhp()
            );

            healthBar.setValue(member.getHp());
            healthBar.setStringPainted(true);
            healthBar.setString(
                    member.getHp() + " / " + member.getMaxhp()
            );

            // Character status
            JLabel statusLabel = new JLabel(
                    member.isAlive() ? "Alive" : "Down"
            );

            statusLabel.setForeground(
                    member.isAlive() ? Color.GREEN : Color.RED
            );

            // Get character equipment
            String weaponName = member.getEquipment().getEquippedWeapon() == null
                    ? "None"
                    : member.getEquipment().getEquippedWeapon().getName();

            String armorName = member.getEquipment().getEquippedArmor() == null
                    ? "None"
                    : member.getEquipment().getEquippedArmor().getName();

// Display equipment and bonuses
            JLabel equipmentLabel = new JLabel(
                    "<html>Weapon: " + weaponName
                            + "<br>Armor: " + armorName
                            + "<br>Attack Bonus: +"
                            + member.getEquipment().getTotalAttackBonus()
                            + "<br>Defense Bonus: +"
                            + member.getEquipment().getTotalDefenseBonus()
                            + "</html>"
            );

            equipmentLabel.setForeground(Color.WHITE);

// Character information
            JPanel information = new JPanel(new GridLayout(4, 1, 5, 5));
            information.setOpaque(false);

            information.add(nameLabel);
            information.add(healthLabel);
            information.add(healthBar);
            information.add(equipmentLabel);

            card.add(information, BorderLayout.CENTER);
            card.add(statusLabel, BorderLayout.EAST);

            characterPanel.add(card);
        }

        // Display party gold
        goldLabel.setText("Gold: " + party.getGold());

        characterPanel.revalidate();
        characterPanel.repaint();
    }
    private void openInventory() {

        Inventory inventory = game.getParty().getInventory();

        // Create inventory window
        JDialog dialog = new JDialog();
        dialog.setTitle("Party Inventory");
        dialog.setSize(500, 400);
        dialog.setModal(true);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        // Inventory list
        DefaultListModel<Item> model = new DefaultListModel<>();

        for (Item item : inventory.getItems()) {
            model.addElement(item);
        }

        JList<Item> itemList = new JList<>(model);
        itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(itemList);

        dialog.add(scrollPane, BorderLayout.CENTER);

        // Item description
        JTextArea details = new JTextArea(4, 20);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);

        itemList.addListSelectionListener(e -> {
            Item selected = itemList.getSelectedValue();

            if (selected != null) {
                details.setText(
                        selected.getName()
                                + "\n\n" + selected.getDescription()
                                + "\nValue: " + selected.getValue() + " gold"
                                + "\nType: " + selected.getItemType()
                );
            }
        });

        dialog.add(new JScrollPane(details), BorderLayout.NORTH);

        // Buttons
        JPanel buttonPanel = new JPanel();

        JButton useButton = new JButton("USE POTION");
        JButton equipButton = new JButton("EQUIP");
        JButton unequipWeaponButton = new JButton("UNEQUIP WEAPON");
        JButton unequipArmorButton = new JButton("UNEQUIP ARMOR");
        JButton closeButton = new JButton("CLOSE");

        buttonPanel.add(useButton);
        buttonPanel.add(equipButton);
        buttonPanel.add(unequipWeaponButton);
        buttonPanel.add(unequipArmorButton);
        buttonPanel.add(closeButton);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Use potion
        useButton.addActionListener(e -> {

            int index = itemList.getSelectedIndex();

            if (index == -1) {
                JOptionPane.showMessageDialog(dialog,
                        "Select an item first.");
                return;
            }

            Item selected = inventory.getItem(index);

            if (!(selected instanceof Potion)) {
                JOptionPane.showMessageDialog(dialog,
                        "That item is not a potion.");
                return;
            }

            GameCharacter target = choosePartyMember(dialog);

            if (target == null) {
                return;
            }

            if (inventory.usePotion(index, target)) {
                JOptionPane.showMessageDialog(dialog,
                        selected.getName() + " was used on "
                                + target.getName() + "!");

                refreshInventoryList(model, inventory);
                refreshParty();
            }
        });

        // Equip weapon or armor
        equipButton.addActionListener(e -> {

            int index = itemList.getSelectedIndex();

            if (index == -1) {
                JOptionPane.showMessageDialog(dialog,
                        "Select an item first.");
                return;
            }

            Item selected = inventory.getItem(index);

            if (!(selected instanceof Weapon)
                    && !(selected instanceof Armor)) {

                JOptionPane.showMessageDialog(dialog,
                        "This item cannot be equipped.");
                return;
            }

            GameCharacter target = choosePartyMember(dialog);

            if (target == null) {
                return;
            }

            Equipment equipment = target.getEquipment();

            // Equip weapon
            if (selected instanceof Weapon) {

                Weapon oldWeapon = equipment.getEquippedWeapon();

                inventory.removeItem(selected);

                if (equipment.equipWeapon((Weapon) selected)) {

                    if (oldWeapon != null) {
                        inventory.addItem(oldWeapon);
                    }

                    JOptionPane.showMessageDialog(dialog,
                            target.getName() + " equipped "
                                    + selected.getName() + "!");
                } else {
                    inventory.addItem(selected);
                }
            }

            // Equip armor
            else if (selected instanceof Armor) {

                Armor oldArmor = equipment.getEquippedArmor();

                inventory.removeItem(selected);

                if (equipment.equipArmor((Armor) selected)) {

                    if (oldArmor != null) {
                        inventory.addItem(oldArmor);
                    }

                    JOptionPane.showMessageDialog(dialog,
                            target.getName() + " equipped "
                                    + selected.getName() + "!");
                } else {
                    inventory.addItem(selected);
                }
            }

            refreshInventoryList(model, inventory);
            refreshParty();
        });

        unequipWeaponButton.addActionListener(e -> {

            GameCharacter target = choosePartyMember(dialog);

            if (target == null) {
                return;
            }

            Equipment equipment = target.getEquipment();

            if (equipment.getEquippedWeapon() == null) {
                JOptionPane.showMessageDialog(dialog,
                        target.getName() + " has no weapon equipped.");
                return;
            }

           // inventory = game.getParty().getInventory();

            if (inventory.isFull()) {
                JOptionPane.showMessageDialog(dialog,
                        "Your inventory is full!");
                return;
            }

            Weapon weapon = equipment.unequipWeapon();

            if (weapon != null) {
                inventory.addItem(weapon);

                JOptionPane.showMessageDialog(dialog,
                        target.getName() + " unequipped "
                                + weapon.getName() + ".");
            }

            refreshInventoryList(model, inventory);
            refreshParty();
        });



        unequipArmorButton.addActionListener(e -> {

            GameCharacter target = choosePartyMember(dialog);

            if (target == null) {
                return;
            }

            Equipment equipment = target.getEquipment();

            if (equipment.getEquippedArmor() == null) {
                JOptionPane.showMessageDialog(dialog,
                        target.getName() + " has no armor equipped.");
                return;
            }

            //inventory = game.getParty().getInventory();

            if (inventory.isFull()) {
                JOptionPane.showMessageDialog(dialog,
                        "Your inventory is full!");
                return;
            }

            Armor armor = equipment.unequipArmor();

            if (armor != null) {
                inventory.addItem(armor);

                JOptionPane.showMessageDialog(dialog,
                        target.getName() + " unequipped "
                                + armor.getName() + ".");
            }

            refreshInventoryList(model, inventory);
            refreshParty();
        });

        closeButton.addActionListener(e -> dialog.dispose());

        if (!model.isEmpty()) {
            itemList.setSelectedIndex(0);
        }
        dialog.setVisible(true);
    }


    private GameCharacter choosePartyMember(Component parent) {

        Party party = game.getParty();

        if (party.getMembers().isEmpty()) {
            return null;
        }

        GameCharacter[] members =
                party.getMembers().toArray(new GameCharacter[0]);

        String[] names = new String[members.length];

        for (int i = 0; i < members.length; i++) {
            names[i] = members[i].getName();
        }

        int choice = JOptionPane.showOptionDialog(
                parent,
                "Choose a party member:",
                "Select Character",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                names,
                names[0]
        );

        if (choice == -1) {
            return null;
        }

        return members[choice];
    }
    private void refreshInventoryList(
            DefaultListModel<Item> model,
            Inventory inventory) {

        model.clear();

        for (Item item : inventory.getItems()) {
            model.addElement(item);
        }
    }
}

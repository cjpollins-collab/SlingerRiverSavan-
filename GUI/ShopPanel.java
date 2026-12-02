
package GUI;

import Engine.GameEngine;
import Items.Item;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ShopPanel extends JPanel {

    private final GameEngine game;

    private final JList<String> shopItemList;
    private final JTextArea shopItemDetails;
    private final JLabel shopGoldLabel;

    public ShopPanel(
            GameEngine game,
            Runnable onBuy,
            Runnable onBack) {

        this.game = game;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(40, 35, 30));

        setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // Shop title
        JLabel title = new JLabel(
                "OASIS TOWN GENERAL STORE",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Serif", Font.BOLD, 32));
        title.setForeground(new Color(220, 175, 100));

        add(title, BorderLayout.NORTH);

        // Player's gold
        shopGoldLabel = new JLabel();

        shopGoldLabel.setFont(new Font("Serif", Font.BOLD, 20));
        shopGoldLabel.setForeground(Color.WHITE);

        // Available items
        shopItemList = new JList<>(new DefaultListModel<>());

        shopItemList.setFont(new Font("Serif", Font.PLAIN, 18));
        shopItemList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane itemScroll = new JScrollPane(shopItemList);

        // Item description
        shopItemDetails = new JTextArea();

        shopItemDetails.setEditable(false);
        shopItemDetails.setLineWrap(true);
        shopItemDetails.setWrapStyleWord(true);
        shopItemDetails.setFont(new Font("Serif", Font.PLAIN, 18));
        shopItemDetails.setBackground(new Color(30, 25, 20));
        shopItemDetails.setForeground(Color.WHITE);
        shopItemDetails.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane detailsScroll = new JScrollPane(shopItemDetails);

        // Left section
        JPanel leftPanel = new JPanel(new BorderLayout(5, 10));
        leftPanel.setBackground(new Color(40, 35, 30));

        JLabel inventoryTitle = new JLabel("AVAILABLE ITEMS");
        inventoryTitle.setForeground(Color.WHITE);
        inventoryTitle.setFont(new Font("Serif", Font.BOLD, 20));

        leftPanel.add(inventoryTitle, BorderLayout.NORTH);
        leftPanel.add(itemScroll, BorderLayout.CENTER);

        // Right section
        JPanel rightPanel = new JPanel(new BorderLayout(5, 10));
        rightPanel.setBackground(new Color(40, 35, 30));

        JLabel detailsTitle = new JLabel("ITEM DETAILS");
        detailsTitle.setForeground(Color.WHITE);
        detailsTitle.setFont(new Font("Serif", Font.BOLD, 20));

        rightPanel.add(detailsTitle, BorderLayout.NORTH);
        rightPanel.add(detailsScroll, BorderLayout.CENTER);

        // Combine sections
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                leftPanel,
                rightPanel
        );

        splitPane.setResizeWeight(0.45);
        splitPane.setDividerLocation(450);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(40, 35, 30));

        centerPanel.add(shopGoldLabel, BorderLayout.NORTH);
        centerPanel.add(splitPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom buttons
        JButton buyButton = new JButton("BUY");
        JButton backButton = new JButton("BACK");

        styleButton(buyButton);
        styleButton(backButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(40, 35, 30));

        bottomPanel.add(buyButton);
        bottomPanel.add(backButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // Update details when selecting an item
        shopItemList.addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                updateShopItemDetails();
            }
        });

        buyButton.addActionListener(e -> onBuy.run());
        backButton.addActionListener(e -> onBack.run());

        refreshShopScreen();
    }

    public void refreshShopScreen() {

        DefaultListModel<String> model =
                (DefaultListModel<String>) shopItemList.getModel();

        model.clear();

        List<Item> stock = game.getShop().getStock();

        shopGoldLabel.setText(
                "Your Gold: " + game.getParty().getGold()
        );

        for (Item item : stock) {

            model.addElement(
                    item.getName() + " - " + item.getValue() + " gold"
            );
        }

        if (model.isEmpty()) {

            shopItemDetails.setText(
                    "The store is currently out of stock."
            );

        } else {

            shopItemList.setSelectedIndex(0);
            updateShopItemDetails();
        }
    }

    private void updateShopItemDetails() {

        int selectedIndex = shopItemList.getSelectedIndex();

        List<Item> stock = game.getShop().getStock();

        if (selectedIndex < 0 || selectedIndex >= stock.size()) {

            shopItemDetails.setText("");
            return;
        }

        Item item = stock.get(selectedIndex);

        shopItemDetails.setText(
                "Name: " + item.getName()
                        + "\n\nType: " + item.getItemType()
                        + "\n\nDescription: " + item.getDescription()
                        + "\n\nPrice: " + item.getValue() + " gold"
        );
    }

    public int getSelectedIndex() {
        return shopItemList.getSelectedIndex();
    }

    private void styleButton(JButton button) {

        button.setFont(new Font("Serif", Font.BOLD, 18));
        button.setBackground(new Color(120, 75, 40));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        button.setPreferredSize(new Dimension(220, 50));
    }
}


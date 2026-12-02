
package GUI;

import Engine.GameEngine;
import World.Bounty;
import World.Chapter;
import java.util.Collections;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class BountyPanel extends JPanel {

    private final GameEngine game;
    private final JPanel bountyPanel;
    private final JLabel chapterTitle;
    private final Consumer<Bounty> onStartBounty;

    public BountyPanel(GameEngine game, Consumer<Bounty> onStartBounty) {
        this.game = game;
        this.onStartBounty = onStartBounty;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(35, 25, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        chapterTitle = new JLabel("BOUNTY BOARD",
                SwingConstants.CENTER);
        chapterTitle.setFont(new Font("Serif", Font.BOLD, 32));
        chapterTitle.setForeground(new Color(220, 175, 100));

        add(chapterTitle, BorderLayout.NORTH);

        bountyPanel = new JPanel();
        bountyPanel.setLayout(new BoxLayout(
                bountyPanel, BoxLayout.Y_AXIS));
        bountyPanel.setBackground(new Color(35, 25, 20));

        JScrollPane scrollPane = new JScrollPane(bountyPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(
                new Color(35, 25, 20));

        add(scrollPane, BorderLayout.CENTER);

        refreshBounties();
    }

    public void refreshBounties() {

        bountyPanel.removeAll();

        World.Location location = game.getCurrentLocation();

        if (location == null) {
            chapterTitle.setText("BOUNTY BOARD");

            JLabel message = new JLabel("Choose a location first.");
            message.setForeground(Color.WHITE);
            bountyPanel.add(message);

        } else {

            String locationName = location.getName();

            int chapterNumber = 0;

            if (locationName.equalsIgnoreCase("Dusted Deserts")) {
                chapterNumber = 1;

            } else if (locationName.equalsIgnoreCase("Blighted Forest")) {
                chapterNumber = 2;
            }

            if (chapterNumber == 0) {

                chapterTitle.setText("BOUNTY BOARD");

                JLabel message = new JLabel(
                        "There is no bounty board at this location."
                );

                message.setForeground(Color.WHITE);
                bountyPanel.add(message);

            } else {

                // Find the chapter matching this location.
                Chapter chapter = null;

                for (int i = 0; i < game.getChapters().size(); i++) {

                    Chapter current = game.getChapters().get(i);

                    if (current.getChapterNumber() == chapterNumber) {
                        chapter = current;
                        break;
                    }
                }

                if (chapter == null) {

                    JLabel message = new JLabel(
                            "This chapter has not been unlocked yet."
                    );

                    message.setForeground(Color.WHITE);
                    bountyPanel.add(message);

                } else {

                    chapterTitle.setText(
                            "CHAPTER " + chapter.getChapterNumber()
                                    + ": " + chapter.getTitle()
                    );

                    JLabel storyLabel = new JLabel(
                            "<html><body style='width: 650px'>"
                                    + chapter.getStory()
                                    + "</body></html>"
                    );

                    storyLabel.setForeground(Color.WHITE);
                    storyLabel.setFont(
                            new Font("Serif", Font.PLAIN, 17)
                    );

                    storyLabel.setBorder(
                            BorderFactory.createEmptyBorder(10, 5, 20, 5)
                    );

                    bountyPanel.add(storyLabel);

                    for (Bounty bounty : chapter.getBounty()) {

                        bountyPanel.add(createBountyCard(bounty));

                        bountyPanel.add(
                                Box.createVerticalStrut(12)
                        );
                    }

                    if (chapter.getBounty().isEmpty()) {

                        JLabel noBounties = new JLabel(
                                "There are no available bounties."
                        );

                        noBounties.setForeground(Color.WHITE);
                        bountyPanel.add(noBounties);
                    }
                }
            }
        }

        bountyPanel.revalidate();
        bountyPanel.repaint();
    }

    private JPanel createBountyCard(Bounty bounty) {
        JPanel card = new JPanel(new BorderLayout(10, 10));

        card.setBackground(new Color(65, 45, 35));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(150, 105, 55), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel information = new JPanel();
        information.setLayout(new BoxLayout(
                information, BoxLayout.Y_AXIS));
        information.setOpaque(false);

        JLabel nameLabel = new JLabel(bounty.getName());
        nameLabel.setFont(
                new Font("Serif", Font.BOLD, 22));
        nameLabel.setForeground(
                new Color(220, 175, 100));

        JTextArea description = new JTextArea(
                bounty.getDescription());
        description.setFont(
                new Font("Serif", Font.PLAIN, 16));
        description.setForeground(Color.WHITE);
        description.setBackground(new Color(65, 45, 35));
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);

        JLabel progressLabel = new JLabel(
                "Progress: " + bounty.getCurrentProgress()
                        + " / " + bounty.getRequiredProgress());

        progressLabel.setForeground(Color.WHITE);

        JProgressBar progressBar = new JProgressBar(
                0, bounty.getRequiredProgress());

        progressBar.setValue(bounty.getCurrentProgress());
        progressBar.setStringPainted(true);

        JLabel rewardLabel = new JLabel(
                "Reward: " + bounty.getExperienceReward()
                        + " XP | " + bounty.getGoldReward() + " Gold");

        rewardLabel.setForeground(
                new Color(255, 215, 120));

        JLabel statusLabel = new JLabel();

        if (bounty.isCompleted()) {
            statusLabel.setText(
                    bounty.areRewardsClaimed()
                            ? "COMPLETED - REWARDS CLAIMED"
                            : "COMPLETED - REWARDS AVAILABLE");

            statusLabel.setForeground(Color.GREEN);
        } else if (!bounty.isUnlocked()) {
        statusLabel.setText("LOCKED");
        statusLabel.setForeground(Color.GRAY);
    } else {
        statusLabel.setText("IN PROGRESS");
        statusLabel.setForeground(Color.WHITE);
    }

        information.add(nameLabel);
        information.add(Box.createVerticalStrut(8));
        information.add(description);
        information.add(Box.createVerticalStrut(8));
        information.add(progressLabel);
        information.add(progressBar);
        information.add(Box.createVerticalStrut(8));
        information.add(rewardLabel);

        card.add(information, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setOpaque(false);

        bottomPanel.add(statusLabel);

        // Start bounty button
        if (!bounty.isCompleted() && bounty.isUnlocked()) {
            JButton huntButton = new JButton("HUNT BOUNTY");

            huntButton.setBackground(new Color(120, 75, 40));
            huntButton.setForeground(Color.WHITE);
            huntButton.setFocusPainted(false);

            huntButton.addActionListener(e -> {
                if (onStartBounty != null) {
                    onStartBounty.accept(bounty);
                }
            });

            bottomPanel.add(huntButton);
        }

        // Claim rewards button
        if (bounty.isCompleted() && !bounty.areRewardsClaimed()) {

            JButton claimButton = new JButton("CLAIM REWARDS");

            claimButton.setBackground(new Color(120, 85, 35));
            claimButton.setForeground(Color.WHITE);
            claimButton.setFocusPainted(false);

            claimButton.addActionListener(e -> {
                boolean success = game.claimBountyRewards(
                        bounty.getName());

                if (success) {
                    JOptionPane.showMessageDialog(
                            this,
                            "You received "
                                    + bounty.getExperienceReward() + " XP and "
                                    + bounty.getGoldReward() + " gold!"
                    );

                    refreshBounties();
                }
            });

            bottomPanel.add(claimButton);
        }

        card.add(bottomPanel, BorderLayout.SOUTH);

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 220));

        return card;
    }
}

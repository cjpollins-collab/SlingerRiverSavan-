package Database;

import Engine.Party;
import characters.GameCharacter;
import characters.Slinger;
import characters.Gunner;
import characters.Shotgun;
import characters.TriggerHappy;
import characters.Daji;
import characters.Sawbone;

import World.Chapter;
import World.Bounty;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class SaveGameDAO {

    public boolean saveGame(
            int chapter,
            String location,
            int gold,
            Party party) {

        if (chapter < 1 || location == null
                || location.trim().isEmpty()
                || gold < 0 || party == null) {
            return false;
        }

        String saveGameSQL =
                "INSERT OR REPLACE INTO game_save "
                        + "(id, current_chapter, current_location, gold) "
                        + "VALUES (1, ?, ?, ?)";

        String deleteCharactersSQL =
                "DELETE FROM character_save";

        String saveCharacterSQL =
                "INSERT OR REPLACE INTO character_save "
                        + "(name, character_type, hp, level, experience, "
                        + "experience_to_next_level, ammo, meds) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseManager.connect()) {

            connection.setAutoCommit(false);

            try {
                // Save chapter, location, and gold.
                try (PreparedStatement statement =
                             connection.prepareStatement(saveGameSQL)) {

                    statement.setInt(1, chapter);
                    statement.setString(2, location);
                    statement.setInt(3, gold);
                    statement.executeUpdate();
                }

                // Replace previously saved party members.
                try (PreparedStatement deleteStatement =
                             connection.prepareStatement(deleteCharactersSQL)) {
                    deleteStatement.executeUpdate();
                }

                // Save every current party member.
                try (PreparedStatement statement =
                             connection.prepareStatement(saveCharacterSQL)) {

                    for (GameCharacter character : party.getMembers()) {

                        int level = 1;
                        int experience = 0;
                        int experienceToNextLevel = 100;
                        int ammo = -1;
                        int meds = -1;

                        if (character instanceof Slinger) {
                            Slinger slinger = (Slinger) character;

                            level = slinger.getLevel();
                            experience = slinger.getExperience();
                            experienceToNextLevel =
                                    slinger.getExperienceToNextLevel();
                        }

                        if (character instanceof Gunner) {
                            ammo = ((Gunner) character).getAmmo();
                        } else if (character instanceof Shotgun) {
                            ammo = ((Shotgun) character).getShells();
                        } else if (character instanceof TriggerHappy) {
                            ammo = ((TriggerHappy) character).getAmmo();
                        } else if (character instanceof Daji) {
                            ammo = ((Daji) character).getAmmo();
                        }

                        if (character instanceof Sawbone) {
                            meds = ((Sawbone) character).getMeds();
                        }

                        statement.setString(1, character.getName());
                        statement.setString(
                                2, character.getClass().getSimpleName());
                        statement.setInt(3, character.getHp());
                        statement.setInt(4, level);
                        statement.setInt(5, experience);
                        statement.setInt(6, experienceToNextLevel);
                        statement.setInt(7, ammo);
                        statement.setInt(8, meds);

                        statement.addBatch();
                    }

                    statement.executeBatch();
                }

                connection.commit();

                System.out.println("Game and party saved successfully!");
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println(
                    "Failed to save game: " + e.getMessage());
            return false;
        }
    }

    public boolean saveBountyProgress(List<Chapter> chapters) {

        if (chapters == null) {
            return false;
        }

        String deleteChaptersSQL =
                "DELETE FROM chapter_save";

        String deleteBountiesSQL =
                "DELETE FROM bounty_save";

        String saveChapterSQL =
                "INSERT INTO chapter_save "
                        + "(chapter_number, unlocked, completed) "
                        + "VALUES (?, ?, ?)";

        String saveBountySQL =
                "INSERT INTO bounty_save "
                        + "(chapter_number, bounty_name, current_progress, "
                        + "completed, rewards_claimed, unlocked, "
                        + "first_completion_recorded, repeatable_enabled) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseManager.connect()) {

            connection.setAutoCommit(false);

            try {

                try (PreparedStatement statement =
                             connection.prepareStatement(deleteChaptersSQL)) {
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(deleteBountiesSQL)) {
                    statement.executeUpdate();
                }

                try (PreparedStatement chapterStatement =
                             connection.prepareStatement(saveChapterSQL);
                     PreparedStatement bountyStatement =
                             connection.prepareStatement(saveBountySQL)) {

                    for (Chapter chapter : chapters) {

                        chapterStatement.setInt(
                                1, chapter.getChapterNumber());
                        chapterStatement.setInt(
                                2, chapter.isUnlocked() ? 1 : 0);
                        chapterStatement.setInt(
                                3, chapter.isCompleted() ? 1 : 0);

                        chapterStatement.addBatch();

                        for (Bounty bounty : chapter.getBounty()) {

                            bountyStatement.setInt(
                                    1, chapter.getChapterNumber());
                            bountyStatement.setString(
                                    2, bounty.getName());
                            bountyStatement.setInt(
                                    3, bounty.getCurrentProgress());
                            bountyStatement.setInt(
                                    4, bounty.isCompleted() ? 1 : 0);
                            bountyStatement.setInt(
                                    5, bounty.areRewardsClaimed() ? 1 : 0);
                            bountyStatement.setInt(
                                    6, bounty.isUnlocked() ? 1 : 0);
                            bountyStatement.setInt(
                                    7, bounty.hasFirstCompletion() ? 1 : 0);
                            bountyStatement.setInt(
                                    8, bounty.isRepeatableEnabled() ? 1 : 0);

                            bountyStatement.addBatch();
                        }
                    }

                    chapterStatement.executeBatch();
                    bountyStatement.executeBatch();
                }

                connection.commit();

                System.out.println("Bounty and chapter progress saved!");
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to save bounty progress: " + e.getMessage());

            return false;
        }
    }

}

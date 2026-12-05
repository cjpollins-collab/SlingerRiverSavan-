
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
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoadGameDAO {

    public int[] loadGame() {

        String sql =
                "SELECT current_chapter, gold "
                        + "FROM game_save WHERE id = 1";

        try (Connection connection = DatabaseManager.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {

                int chapter = result.getInt("current_chapter");
                int gold = result.getInt("gold");

                System.out.println("Game loaded successfully!");

                return new int[]{chapter, gold};
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to load game: " + e.getMessage()
            );
        }

        return null;
    }

    public String loadLocation() {

        String sql =
                "SELECT current_location "
                        + "FROM game_save WHERE id = 1";

        try (Connection connection = DatabaseManager.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getString("current_location");
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to load location: " + e.getMessage()
            );
        }

        return null;
    }

    public boolean loadParty(Party party) {

        if (party == null) {
            return false;
        }

        String sql =
                "SELECT name, character_type, hp, level, "
                        + "experience, experience_to_next_level, "
                        + "ammo, meds FROM character_save";

        try (Connection connection = DatabaseManager.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                String name = result.getString("name");
                String characterType =
                        result.getString("character_type");

                GameCharacter character = party.getMember(name);

                // Only restore characters already in the party.
                if (character == null
                        || !character.getClass().getSimpleName()
                        .equals(characterType)) {
                    continue;
                }

                character.setHp(result.getInt("hp"));

                if (character instanceof Slinger) {

                    Slinger slinger = (Slinger) character;

                    slinger.restoreProgress(
                            result.getInt("level"),
                            result.getInt("experience"),
                            result.getInt("experience_to_next_level")
                    );
                }

                int ammo = result.getInt("ammo");
                int meds = result.getInt("meds");

                if (ammo >= 0) {

                    if (character instanceof Gunner) {
                        ((Gunner) character).setAmmo(ammo);

                    } else if (character instanceof Shotgun) {
                        ((Shotgun) character).setShells(ammo);

                    } else if (character instanceof TriggerHappy) {
                        ((TriggerHappy) character).setAmmo(ammo);

                    } else if (character instanceof Daji) {
                        ((Daji) character).setAmmo(ammo);
                    }
                }

                if (meds >= 0 && character instanceof Sawbone) {
                    ((Sawbone) character).setMeds(meds);
                }

                System.out.println(
                        "Restored character: " + character.getName()
                );
            }

            System.out.println("Party data loaded successfully!");
            return true;

        } catch (SQLException | IllegalArgumentException e) {

            System.out.println(
                    "Failed to load party: " + e.getMessage()
            );

            return false;
        }
    }

    public boolean loadBountyProgress(List<Chapter> chapters) {

        if (chapters == null) {
            return false;
        }

        String chapterSQL =
                "SELECT chapter_number, unlocked, completed "
                        + "FROM chapter_save";

        String bountySQL =
                "SELECT bounty_name, current_progress, completed, "
                        + "rewards_claimed, unlocked, "
                        + "first_completion_recorded, repeatable_enabled "
                        + "FROM bounty_save WHERE chapter_number = ?";

        try (Connection connection = DatabaseManager.connect();
             PreparedStatement chapterStatement =
                     connection.prepareStatement(chapterSQL);
             ResultSet chapterResults =
                     chapterStatement.executeQuery()) {

            while (chapterResults.next()) {

                int chapterNumber =
                        chapterResults.getInt("chapter_number");

                for (Chapter chapter : chapters) {

                    if (chapter.getChapterNumber() == chapterNumber) {

                        chapter.restoreState(
                                chapterResults.getInt("unlocked") == 1,
                                chapterResults.getInt("completed") == 1
                        );

                        break;
                    }
                }
            }

            try (PreparedStatement bountyStatement =
                         connection.prepareStatement(bountySQL)) {

                for (Chapter chapter : chapters) {

                    bountyStatement.setInt(
                            1, chapter.getChapterNumber());

                    try (ResultSet bountyResults =
                                 bountyStatement.executeQuery()) {

                        while (bountyResults.next()) {

                            String bountyName =
                                    bountyResults.getString("bounty_name");

                            for (Bounty bounty : chapter.getBounty()) {

                                if (bounty.getName().equals(bountyName)) {

                                    bounty.restoreState(
                                            bountyResults.getInt("current_progress"),
                                            bountyResults.getInt("completed") == 1,
                                            bountyResults.getInt("rewards_claimed") == 1,
                                            bountyResults.getInt("unlocked") == 1,
                                            bountyResults.getInt("first_completion_recorded") == 1,
                                            bountyResults.getInt("repeatable_enabled") == 1
                                    );

                                    break;
                                }
                            }
                        }
                    }
                }
            }

            System.out.println("Bounty and chapter progress loaded!");
            return true;

        } catch (SQLException | IllegalArgumentException e) {

            System.out.println(
                    "Failed to load bounty progress: " + e.getMessage());

            return false;
        }
    }

}

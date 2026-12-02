
package characters;

public class BeastmasterBandit extends Enemy {

    public BeastmasterBandit() {
        super(
                "Beastmaster Bandit",
                150,
                150,
                25,
                10,
                75,
                50
        );
    }

    @Override
    public String getCombatRole() {
        return "Elite Enemy";
    }

    @Override
    public String getBehaviorDescription() {
        return "A dangerous bandit who commands the creatures of the Blighted Forest.";
    }
}

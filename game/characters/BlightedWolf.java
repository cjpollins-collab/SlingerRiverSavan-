
package characters;

public class BlightedWolf extends Enemy {

    public BlightedWolf() {
        super(
                "Blighted Wolf",
                90,
                90,
                18,
                4,
                35,
                20
        );
    }

    @Override
    public String getCombatRole() {
        return "Fast Attacker";
    }

    @Override
    public String getBehaviorDescription() {
        return "A corrupted wolf that attacks quickly with its claws.";
    }
}

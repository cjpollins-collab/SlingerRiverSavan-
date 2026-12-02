
package characters;

public class CorruptedAlpha extends Enemy {

    public CorruptedAlpha() {
        super(
                "Corrupted Alpha",
                300,
                300,
                35,
                15,
                150,
                100
        );
    }

    @Override
    public String getCombatRole() {
        return "Forest Boss";
    }

    @Override
    public String getBehaviorDescription() {
        return "The most powerful creature in the Blighted Forest, consumed by corruption.";
    }
}

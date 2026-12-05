
package World;

public class Location {

    private final String name;
    private final String description;
    private final boolean safeZone;
    private boolean discovered;
    private boolean unlocked;

    public Location(String name, String description,
                    boolean safeZone) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Location name cannot be empty.");
        }

        if (description == null) {
            throw new IllegalArgumentException(
                    "Description cannot be null.");
        }

        this.name = name;
        this.description = description;
        this.safeZone = safeZone;
        this.discovered = false;
        this.unlocked = true;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isSafeZone() {
        return safeZone;
    }

    public boolean isDiscovered() {
        return discovered;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public void unlock() {
        unlocked = true;
        System.out.println(name + " has been unlocked!");
    }

    public void lock() {
        unlocked = false;
        discovered = false;
    }

    public void discover() {
        if (!unlocked) {
            return;
        }

        discovered = true;
        System.out.println("Discovered: " + name);
    }

    public void displayInfo() {
        System.out.println("\n=== " + name + " ===");
        System.out.println(description);
        System.out.println("Safe zone: "
                + (safeZone ? "Yes" : "No"));
        System.out.println("Status: "
                + (unlocked ? "Unlocked" : "Locked"));
    }

    @Override
    public String toString() {
        if (!unlocked) {
            return name + " (Locked)";
        }

        return name + (discovered ? " (Discovered)" : "");
    }
}

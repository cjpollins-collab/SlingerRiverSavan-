package characters;

public class Daji extends Slinger {
    private int ammo;
    private int mag;/*not clips*/
    public Daji(String name) {
        super(name, 120, 120, 15, 30);

        mag = 3;
        ammo = mag;
    }
    @Override
    public int shootingGun(GameCharacter target) {
        if (target == null || !isAlive() || !target.isAlive()) {
            return 0;
        }
        if (ammo < 1) {
            System.out.println("Out of ammo! Needs to reload");
            return 0;
        }

        // 2. Consume the ammo
        ammo -= 1;

        if (doesAttackMiss(target,0.5)) {
            System.out.println(getName() + " missed the shot!");
            return 0;
        }

        int damageDealt = target.takeDamage(getAttack() + 40);
        System.out.println(getName() + " shoots " + target.getName() + " for "
                + damageDealt + " damage!");;
        return damageDealt;
    }

    public int focusedShot(GameCharacter target) {
        if (target == null || !isAlive() || !target.isAlive()) {
            return 0;
        }

        if (ammo < 2) {
            System.out.println("Not enough ammo for Focused Shot!");
            return 0;
        }

        ammo -= 2;
        if (doesAttackMiss(target,0.2)) {
            System.out.println(getName() + " missed the shot!");
            return 0;
        }



        int damageDealt = target.takeDamage(getAttack() + 90);

        System.out.println(getName() + " fires on " + target.getName() + " for "
                + damageDealt + " damage!");;
        return damageDealt;
    }
//
    /** Restores ammo without exceeding the maximum. */
    public void reload() {
        if (!isAlive()) return;
        this.ammo = this.mag;
        System.out.println(getName() + " reloaded! Ammo is back to " + mag + "/" + mag);
    }

    protected double getMissChance() {

        return 0.10;
    }

    @Override
    public void printCombatMenu() {
        System.out.println("1. Sniper Shot");
        System.out.println("2. Rapid Fire");
        System.out.println("3. Reload");
        System.out.println("4. Dodge");
    }

    @Override
    public int getMaxCombatChoices() {
        return 3;
    }

    @Override
    public void executeCombatAction(int choice, GameCharacter target, java.util.List<GameCharacter> allies) {
        switch (choice) {
            case 1:
                this.shootingGun(target);
                break;
            case 2:
                this.focusedShot(target);
                break;
            case 3:
                this.reload();
                break;
            case 5:
                this.setDodging(true);
                System.out.println(getName() + " prepares to dodge!");
                break;
            default:
                System.out.println("Invalid action selection.");
                break;
        }
    }


    @Override
    public String getCombatRole() {

        return "Sniper: High damage with precision";
    }

    @Override
    public String getAmmoStatus() {
        return "Ammo: " + ammo + "/" + mag;
    }

    @Override
    public String getStatus() {
        return super.getStatus()
                + " | Ammo: " + ammo + "/" + mag;
    }

    public int getAmmo() {
        return ammo;
    }

    public int getMagazineSize() {
        return mag;
    }

    public void setAmmo(int ammo) {
        if (ammo < 0 || ammo > mag) {
            throw new IllegalArgumentException(
                    "Ammo must be between 0 and magazine capacity."
            );
        }

        this.ammo = ammo;
    }

}


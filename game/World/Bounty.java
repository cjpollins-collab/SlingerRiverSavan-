
package World;

public class Bounty {

    private final String name;
    private final String description;
    private final int requiredProgress;
    private final int experienceReward;
    private final int goldReward;
    private final int restockPoints;

    private int currentProgress;
    private boolean completed;
    private boolean rewardsClaimed;

    private boolean unlocked;
    private boolean firstCompletionRecorded;
    private boolean repeatableEnabled;

    public Bounty(String name, String description,
                  int requiredProgress, int experienceReward,
                  int goldReward, int restockPoints) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Quest name cannot be empty.");
        }

        if (description == null) {
            throw new IllegalArgumentException(
                    "Description cannot be null.");
        }

        if (requiredProgress <= 0
                || experienceReward < 0 || goldReward < 0 || restockPoints < 0) {
            throw new IllegalArgumentException(
                    "Invalid quest requirements or rewards.");
        }

        this.name = name;
        this.description = description;
        this.requiredProgress = requiredProgress;
        this.experienceReward = experienceReward;
        this.goldReward = goldReward;
        this.restockPoints = restockPoints;

        currentProgress = 0;
        completed = false;
        rewardsClaimed = false;

        unlocked = false;
        firstCompletionRecorded = false;
        repeatableEnabled = false;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getExperienceReward() {
        return experienceReward;
    }

    public int getGoldReward() {
        return goldReward;
    }

    public int getCurrentProgress() {
        return currentProgress;
    }

    public int getRequiredProgress() {
        return requiredProgress;
    }

    public int getRestockPoints() {
        return restockPoints;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean areRewardsClaimed() {
        return rewardsClaimed;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public boolean hasFirstCompletion() {
        return firstCompletionRecorded;
    }

    public boolean isRepeatableEnabled() {
        return repeatableEnabled;
    }

    public void unlock() {
        unlocked = true;
    }

    public void enableReplay() {
        repeatableEnabled = true;

        // If the original reward was already claimed,
        // prepare the bounty for another hunt.
        prepareForReplay();
    }

    public void addProgress(int amount) {
        if (!unlocked || amount <= 0 || completed) {
            return;
        }

        currentProgress = Math.min(
                requiredProgress, currentProgress + amount);

        System.out.println(name + ": " + currentProgress
                + "/" + requiredProgress);

        if (currentProgress >= requiredProgress) {
            completed = true;
            firstCompletionRecorded = true;

            System.out.println("Quest completed: " + name);
        }
    }

    public boolean claimRewards() {
        if (!completed || rewardsClaimed) {
            return false;
        }

        rewardsClaimed = true;

        System.out.println("Rewards available: "
                + experienceReward + " XP and "
                + goldReward + " gold.");

        return true;
    }

    public void prepareForReplay() {
        if (!repeatableEnabled || !completed || !rewardsClaimed) {
            return;
        }

        currentProgress = 0;
        completed = false;
        rewardsClaimed = false;

        // firstCompletionRecorded stays true permanently.
        System.out.println(name + " is available for another hunt.");
    }

    public void displayQuest() {
        System.out.println("\nQuest: " + name);
        System.out.println(description);
        System.out.println("Progress: " + currentProgress
                + "/" + requiredProgress);
        System.out.println("Status: "
                + (completed ? "Completed"
                : unlocked ? "In Progress" : "Locked"));
    }


    public void restoreState(
            int currentProgress,
            boolean completed,
            boolean rewardsClaimed,
            boolean unlocked,
            boolean firstCompletionRecorded,
            boolean repeatableEnabled) {

        if (currentProgress < 0
                || currentProgress > requiredProgress) {
            throw new IllegalArgumentException(
                    "Invalid saved bounty progress."
            );
        }

        if (rewardsClaimed && !completed) {
            throw new IllegalArgumentException(
                    "Uncompleted bounty cannot have claimed rewards."
            );
        }

        if (completed && currentProgress != requiredProgress) {
            throw new IllegalArgumentException(
                    "Completed bounty must have full progress."
            );
        }

        this.currentProgress = currentProgress;
        this.completed = completed;
        this.rewardsClaimed = rewardsClaimed;
        this.unlocked = unlocked;
        this.firstCompletionRecorded = firstCompletionRecorded;
        this.repeatableEnabled = repeatableEnabled;
    }

}

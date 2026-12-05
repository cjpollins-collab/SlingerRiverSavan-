
package Tests;

import World.Chapter;
import World.Bounty;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ChapterTest {

    @Test
    public void testChapterCreation() {
        Chapter chapter = new Chapter(
                1, "The Beginning", "Your journey begins."
        );

        assertEquals(1, chapter.getChapterNumber());
        assertEquals("The Beginning", chapter.getTitle());
        assertEquals("Your journey begins.", chapter.getStory());
    }

    @Test
    public void testFirstChapterUnlockedByDefault() {
        Chapter chapter = new Chapter(
                1, "The Beginning", "Story"
        );

        assertTrue(chapter.isUnlocked());
    }

    @Test
    public void testOtherChaptersLockedByDefault() {
        Chapter chapter = new Chapter(
                2, "The Forest", "Story"
        );

        assertFalse(chapter.isUnlocked());
    }

    @Test
    public void testInvalidChapterNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Chapter(0, "Title", "Story")
        );
    }

    @Test
    public void testEmptyChapterTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Chapter(1, "", "Story")
        );
    }

    @Test
    public void testNullChapterTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Chapter(1, null, "Story")
        );
    }

    @Test
    public void testNullStory() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Chapter(1, "Title", null)
        );
    }

    @Test
    public void testUnlockChapter() {
        Chapter chapter = new Chapter(
                2, "The Forest", "Story"
        );

        chapter.unlock();

        assertTrue(chapter.isUnlocked());
    }

    @Test
    public void testAddBounty() {
        Chapter chapter = new Chapter(
                1, "The Beginning", "Story"
        );

        Bounty bounty = new Bounty(
                "Bandit Hunt", "Defeat bandits.", 3, 100, 50, 2
        );

        chapter.addBounty(bounty);

        assertEquals(1, chapter.getBounty().size());
        assertSame(bounty, chapter.getBounty().get(0));
    }

    @Test
    public void testAddDuplicateBounty() {
        Chapter chapter = new Chapter(
                1, "The Beginning", "Story"
        );

        Bounty bounty = new Bounty(
                "Bandit Hunt", "Defeat bandits.", 3, 100, 50, 2
        );

        chapter.addBounty(bounty);
        chapter.addBounty(bounty);

        assertEquals(1, chapter.getBounty().size());
    }

    @Test
    public void testBountyListCannotBeModified() {
        Chapter chapter = new Chapter(
                1, "The Beginning", "Story"
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> chapter.getBounty().add(
                        new Bounty(
                                "Test", "Description", 1, 10, 10, 0
                        )
                )
        );
    }

    @Test
    public void testChapterCannotCompleteWithIncompleteBounty() {
        Chapter chapter = new Chapter(
                1, "The Beginning", "Story"
        );

        Bounty bounty = new Bounty(
                "Bandit Hunt", "Defeat bandits.", 3, 100, 50, 2
        );

        bounty.unlock();
        chapter.addBounty(bounty);

        assertFalse(chapter.completeChapter());
        assertFalse(chapter.isCompleted());
    }

    @Test
    public void testChapterCompletesAfterBountyCompletion() {
        Chapter chapter = new Chapter(
                1, "The Beginning", "Story"
        );

        Bounty bounty = new Bounty(
                "Bandit Hunt", "Defeat bandits.", 3, 100, 50, 2
        );

        bounty.unlock();
        chapter.addBounty(bounty);
        bounty.addProgress(3);

        assertTrue(chapter.completeChapter());
        assertTrue(chapter.isCompleted());
    }

    @Test
    public void testChapterCannotCompleteTwice() {
        Chapter chapter = new Chapter(
                1, "The Beginning", "Story"
        );

        assertTrue(chapter.completeChapter());
        assertFalse(chapter.completeChapter());
    }

    @Test
    public void testEmptyChapterCanComplete() {
        Chapter chapter = new Chapter(
                1, "The Beginning", "Story"
        );

        assertTrue(chapter.completeChapter());
    }

    @Test
    public void testRepeatableBountyDoesNotPreventChapterCompletionAfterFirstCompletion() {
        Chapter chapter = new Chapter(
                1, "The Beginning", "Story"
        );

        Bounty bounty = new Bounty(
                "Bandit Hunt", "Defeat bandits.", 2, 100, 50, 2
        );

        bounty.unlock();
        chapter.addBounty(bounty);

        bounty.addProgress(2);
        bounty.claimRewards();
        bounty.enableReplay();

        assertTrue(bounty.isRepeatableEnabled());
        assertFalse(bounty.isCompleted());
        assertTrue(chapter.completeChapter());
    }
}

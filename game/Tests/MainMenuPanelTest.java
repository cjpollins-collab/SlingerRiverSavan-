
package Tests;

import GUI.MainMenuPanel;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

public class MainMenuPanelTest {

    private MainMenuPanel createPanel() {
        return new MainMenuPanel(
                () -> {},
                () -> {},
                () -> {}
        );
    }

    private JButton findButton(MainMenuPanel panel, String text) {
        for (Component component : panel.getComponents()) {
            if (component instanceof JButton) {
                JButton button = (JButton) component;

                if (button.getText().equals(text)) {
                    return button;
                }
            }
        }

        return null;
    }

    private JLabel findLabel(MainMenuPanel panel, String text) {
        for (Component component : panel.getComponents()) {
            if (component instanceof JLabel) {
                JLabel label = (JLabel) component;

                if (label.getText().equals(text)) {
                    return label;
                }
            }
        }

        return null;
    }

    @Test
    public void testPanelCreation() {
        MainMenuPanel panel = createPanel();

        assertNotNull(panel);
    }

    @Test
    public void testPanelUsesGridBagLayout() {
        MainMenuPanel panel = createPanel();

        assertTrue(panel.getLayout() instanceof GridBagLayout);
    }

    @Test
    public void testPanelBackgroundColor() {
        MainMenuPanel panel = createPanel();

        assertEquals(new Color(35, 25, 20), panel.getBackground());
    }

    @Test
    public void testTitleIsDisplayed() {
        MainMenuPanel panel = createPanel();

        JLabel title = findLabel(panel, "SLINGER RIVER SAVAN");

        assertNotNull(title);
    }

    @Test
    public void testSubtitleIsDisplayed() {
        MainMenuPanel panel = createPanel();

        JLabel subtitle = findLabel(
                panel,
                "Corruption plagues this land."
        );

        assertNotNull(subtitle);
    }

    @Test
    public void testTitleFont() {
        MainMenuPanel panel = createPanel();

        JLabel title = findLabel(panel, "SLINGER RIVER SAVAN");

        assertEquals("Serif", title.getFont().getFamily());
        assertEquals(48, title.getFont().getSize());
        assertTrue(title.getFont().isBold());
    }

    @Test
    public void testSubtitleFont() {
        MainMenuPanel panel = createPanel();

        JLabel subtitle = findLabel(
                panel,
                "Corruption plagues this land."
        );

        assertEquals("Serif", subtitle.getFont().getFamily());
        assertEquals(22, subtitle.getFont().getSize());
        assertTrue(subtitle.getFont().isItalic());
    }

    @Test
    public void testTitleForegroundColor() {
        MainMenuPanel panel = createPanel();

        JLabel title = findLabel(panel, "SLINGER RIVER SAVAN");

        assertEquals(new Color(220, 175, 100), title.getForeground());
    }

    @Test
    public void testSubtitleForegroundColor() {
        MainMenuPanel panel = createPanel();

        JLabel subtitle = findLabel(
                panel,
                "Corruption plagues this land."
        );

        assertEquals(Color.WHITE, subtitle.getForeground());
    }

    @Test
    public void testNewGameButtonExists() {
        MainMenuPanel panel = createPanel();

        assertNotNull(findButton(panel, "NEW GAME"));
    }

    @Test
    public void testExitButtonExists() {
        MainMenuPanel panel = createPanel();

        assertNotNull(findButton(panel, "EXIT"));
    }

    @Test
    public void testNewGameButtonStyling() {
        MainMenuPanel panel = createPanel();

        JButton button = findButton(panel, "NEW GAME");

        assertEquals("Serif", button.getFont().getFamily());
        assertEquals(18, button.getFont().getSize());
        assertTrue(button.getFont().isBold());
        assertEquals(new Color(120, 75, 40), button.getBackground());
        assertEquals(Color.WHITE, button.getForeground());
        assertFalse(button.isFocusPainted());
        assertEquals(new Dimension(220, 50), button.getPreferredSize());
    }

    @Test
    public void testExitButtonStyling() {
        MainMenuPanel panel = createPanel();

        JButton button = findButton(panel, "EXIT");

        assertEquals("Serif", button.getFont().getFamily());
        assertEquals(18, button.getFont().getSize());
        assertTrue(button.getFont().isBold());
        assertEquals(new Color(120, 75, 40), button.getBackground());
        assertEquals(Color.WHITE, button.getForeground());
        assertFalse(button.isFocusPainted());
        assertEquals(new Dimension(220, 50), button.getPreferredSize());
    }

    @Test
    public void testNewGameButtonCallback() {
        AtomicBoolean called = new AtomicBoolean(false);

        MainMenuPanel panel = new MainMenuPanel(
                () -> called.set(true),
                () -> {},
                () -> {}
        );

        JButton button = findButton(panel, "NEW GAME");

        button.doClick();

        assertTrue(called.get());
    }

    @Test
    public void testExitButtonCallback() {
        AtomicBoolean called = new AtomicBoolean(false);

        MainMenuPanel panel = new MainMenuPanel(
                () -> {},
                () -> {},
                () -> called.set(true)
        );

        JButton button = findButton(panel, "EXIT");

        button.doClick();

        assertTrue(called.get());
    }

    @Test
    public void testPanelHasFiveComponents() {
        MainMenuPanel panel = createPanel();

        assertEquals(5, panel.getComponentCount());
    }

    @Test
    public void testLoadGameButtonExists() {
        MainMenuPanel panel = createPanel();

        assertNotNull(findButton(panel, "LOAD GAME"));
    }

    @Test
    public void testLoadGameButtonCallback() {
        AtomicBoolean called = new AtomicBoolean(false);

        MainMenuPanel panel = new MainMenuPanel(
                () -> {},
                () -> called.set(true),
                () -> {}
        );

        JButton button = findButton(panel, "LOAD GAME");

        button.doClick();

        assertTrue(called.get());
    }
}

/* SPDX-License-Identifier: BSD-2-Clause
 * Copyright (c) 2026, Brettgod1355 <github.com/Brettgod1355>. See LICENSE.
 */
package com.sidebarfavorites;

import java.awt.Component;
import java.awt.Container;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class FavoritesPanelTest
{
    @Test
    public void addPickerFiltersAndAddsTheChosenPanel() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            AtomicReference<String> added = new AtomicReference<>();
            FavoritesPanel panel = new FavoritesPanel(() -> {}, id -> {}, added::set,
                id -> {}, (id, gap) -> {}, () -> {});
            panel.update(Favorites.empty().add("A", "Alpha"), Arrays.asList(
                new PanelCatalog.Entry("A", "Alpha", null, true),
                new PanelCatalog.Entry("B", "Beta", null, true),
                new PanelCatalog.Entry("C", "Gamma", null, false)), true, null);
            button(panel, "Add").doClick();
            JTextField search = find(panel, JTextField.class);
            search.setText("Alpha");
            assertFalse(button(panel, "Add selected").isEnabled());
            search.setText("Gamma");
            assertFalse(button(panel, "Add selected").isEnabled());
            search.setText("beTA");
            assertTrue(button(panel, "Add selected").isEnabled());
            button(panel, "Add selected").doClick();
            assertEquals("B", added.get());
            assertTrue(button(panel, "Add").isVisible());
        });
    }

    @Test
    public void favoritesSavedWithATooltipMatchTheirPanelByClass() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            FavoritesPanel panel = new FavoritesPanel(() -> {}, id -> {}, id -> {},
                id -> {}, (id, gap) -> {}, () -> {});
            // 1.0.5 saved "class\ntooltip"; the 1.13.10 sidebar lists the class alone.
            panel.update(Favorites.empty().add("com.a.AlphaPanel\nAlpha", "Alpha"), Arrays.asList(
                new PanelCatalog.Entry("com.a.AlphaPanel", "Alpha", null, true),
                new PanelCatalog.Entry("com.b.BetaPanel", "Beta", null, true)), true, null);
            FavoritesList list = find(panel, FavoritesList.class);
            assertTrue(list.getModel().getElementAt(0).available);
            assertEquals("Alpha", list.getModel().getElementAt(0).title);
            button(panel, "Add").doClick();
            JTextField search = find(panel, JTextField.class);
            search.setText("Alpha");
            assertFalse(button(panel, "Add selected").isEnabled());
            search.setText("Beta");
            assertTrue(button(panel, "Add selected").isEnabled());
        });
    }

    @Test
    public void unavailableFavoriteIsKeptAndCanBeRemoved() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            AtomicReference<String> removed = new AtomicReference<>();
            FavoritesPanel panel = new FavoritesPanel(() -> {}, id -> {}, id -> {},
                removed::set, (id, gap) -> {}, () -> {});
            panel.update(Favorites.empty().add("A", "Alpha"), Arrays.asList(), true, null);
            FavoritesList list = find(panel, FavoritesList.class);
            assertEquals(1, list.getModel().getSize());
            assertFalse(list.getModel().getElementAt(0).available);
            assertFalse(button(panel, "Remove").isEnabled());
            button(panel, "Edit").doClick();
            assertNotNull(button(panel, "Done"));
            list.setSelectedIndex(0);
            button(panel, "Remove").doClick();
            assertEquals("A", removed.get());
            panel.update(Favorites.empty(), Arrays.asList(), false, "Unreadable favorites");
            assertFalse(button(panel, "Add").isEnabled());
            assertTrue(button(panel, "Reset saved favorites").isVisible());
        });
    }

    @Test
    public void plusAddsWithoutLeavingPickerAndEmptySpaceDoesNothing() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            AtomicReference<String> added = new AtomicReference<>();
            FavoritesPanel panel = new FavoritesPanel(() -> {}, id -> {}, added::set,
                id -> {}, (id, gap) -> {}, () -> {});
            panel.update(Favorites.empty(), Arrays.asList(
                new PanelCatalog.Entry("A", "Alpha", null, true)), true, null);
            button(panel, "Add").doClick();
            Container picker = find(panel, JTextField.class).getParent().getParent();
            javax.swing.JList<?> choices = find(picker, javax.swing.JList.class);
            choices.setSize(220, 200);
            clickPlus(choices, 210, 10);
            assertEquals("A", added.get());
            assertNotNull(button(panel, "Back"));
            added.set(null);
            clickPlus(choices, 210, 150);
            assertNull(added.get());
            clickPlus(choices, 50, 10);
            assertNull(added.get());
        });
    }

    private static void clickPlus(javax.swing.JList<?> list, int x, int y)
    {
        for (java.awt.event.MouseListener listener : list.getMouseListeners())
        {
            if (listener.getClass().getName().startsWith(FavoritesPanel.class.getName() + "$"))
            {
                listener.mousePressed(new java.awt.event.MouseEvent(list,
                    java.awt.event.MouseEvent.MOUSE_PRESSED, 1, 0, x, y, 1, false,
                    java.awt.event.MouseEvent.BUTTON1));
                listener.mouseReleased(new java.awt.event.MouseEvent(list,
                    java.awt.event.MouseEvent.MOUSE_RELEASED, 2, 0, x, y, 1, false,
                    java.awt.event.MouseEvent.BUTTON1));
            }
        }
    }

    @Test
    public void settingsSyncDoesNotWriteAndUserChangesUseSharedKeys() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            java.util.Map<String, Object> writes = new java.util.HashMap<>();
            FavoritesPanel panel = new FavoritesPanel(() -> {}, id -> {}, id -> {},
                id -> {}, (id, gap) -> {}, () -> {});
            panel.configure(writes::put, (id, key) -> {});
            panel.syncSettings(new SidebarFavoritesConfig() {});
            assertTrue(writes.isEmpty());
            // From 1.0.6 RuneLite places sidebar icons itself, so there is no position control.
            assertNull(find(panel, javax.swing.JComboBox.class));
            find(panel, javax.swing.JCheckBox.class).doClick();
            assertEquals(false, writes.get(SidebarFavoritesConfig.SHOW_INSTRUCTIONS));
            javax.swing.JCheckBox hotkeysClose = checkBox(panel, "Hotkeys also close");
            assertTrue(hotkeysClose.isSelected());
            hotkeysClose.doClick();
            assertEquals(false, writes.get(SidebarFavoritesConfig.HOTKEYS_CLOSE));
            javax.swing.JCheckBox updateMessage = checkBox(panel, "Say when updated");
            assertTrue(updateMessage.isSelected());
            updateMessage.doClick();
            assertEquals(false, writes.get(SidebarFavoritesConfig.UPDATE_MESSAGE));
        });
    }

    @Test
    public void firstOpenDoesNotDemandATallerWindow() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            FavoritesPanel panel = new FavoritesPanel(() -> {}, id -> {}, id -> {},
                id -> {}, (id, gap) -> {}, () -> {});
            panel.configure((key, value) -> {}, (id, key) -> {});
            panel.setShowInstructions(true);
            panel.update(Favorites.empty().add("A", "Alpha").add("B", "Beta"), Arrays.asList(
                new PanelCatalog.Entry("A", "Alpha", null, true)), true, null);
            // RuneLite grows the client to fit the panel's minimum size. When Favorites is the
            // first panel opened, that is asked before anything has laid the panel out.
            int minimum = panel.getMinimumSize().height;
            int preferred = panel.getPreferredSize().height;
            assertTrue("minimum height " + minimum + " exceeds preferred height " + preferred,
                minimum <= preferred);
        });
    }

    private static JButton button(Container root, String text)
    {
        for (Component child : root.getComponents())
        {
            if (child instanceof JButton && text.equals(((JButton) child).getText()))
            {
                return (JButton) child;
            }
            if (child instanceof Container)
            {
                JButton found = button((Container) child, text);
                if (found != null) { return found; }
            }
        }
        return null;
    }

    private static javax.swing.JCheckBox checkBox(Container root, String text)
    {
        for (Component child : root.getComponents())
        {
            if (child instanceof javax.swing.JCheckBox && text.equals(((javax.swing.JCheckBox) child).getText()))
            {
                return (javax.swing.JCheckBox) child;
            }
            if (child instanceof Container)
            {
                javax.swing.JCheckBox found = checkBox((Container) child, text);
                if (found != null) { return found; }
            }
        }
        return null;
    }

    private static <T> T find(Container root, Class<T> type)
    {
        for (Component child : root.getComponents())
        {
            if (type.isInstance(child)) { return type.cast(child); }
            if (child instanceof Container)
            {
                T found = find((Container) child, type);
                if (found != null) { return found; }
            }
        }
        return null;
    }
}

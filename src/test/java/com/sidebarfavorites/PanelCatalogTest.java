/* SPDX-License-Identifier: BSD-2-Clause
 * Copyright (c) 2026, Brettgod1355 <github.com/Brettgod1355>. See LICENSE.
 */
package com.sidebarfavorites;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.laf.RuneLiteLAF;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class PanelCatalogTest
{
    @BeforeClass
    public static void lookAndFeel() throws Exception
    {
        SwingUtilities.invokeAndWait(RuneLiteLAF::setup);
    }

    @Test
    public void discoveryListsOtherPanelsByClassAndOpensThroughTheToolbar() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            Fixture fixture = new Fixture();
            List<Component> original = Arrays.asList(fixture.sidebar.getComponents());
            List<PanelCatalog.Entry> entries = fixture.catalog.entries();
            assertEquals(2, entries.size());
            assertEquals(AlphaPanel.class.getName(), entries.get(0).id);
            assertEquals("Alpha", entries.get(0).title);
            assertEquals("Beta", entries.get(1).title);
            assertNull(entries.get(0).icon);
            assertTrue(entries.get(0).available);
            assertTrue(fixture.catalog.open(entries.get(1).id));
            assertEquals(Arrays.asList(BetaPanel.class.getName()), fixture.sidebar.opened);
            assertTrue(fixture.beta.getWrappedPanel().isVisible());
            // Reading and opening never add, remove or reorder the sidebar's children.
            assertEquals(original, Arrays.asList(fixture.sidebar.getComponents()));
        });
    }

    @Test
    public void favoritesSavedBeforeTheNewSidebarStillMatchByClass() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            Fixture fixture = new Fixture();
            String old = AlphaPanel.class.getName() + "\nAlpha tooltip";
            assertEquals(AlphaPanel.class.getName(), PanelCatalog.key(old));
            assertTrue(PanelCatalog.same(old, AlphaPanel.class.getName()));
            assertFalse(PanelCatalog.same(old, BetaPanel.class.getName()));
            assertTrue(fixture.catalog.open(old));
            assertEquals(Arrays.asList(AlphaPanel.class.getName()), fixture.sidebar.opened);
            assertTrue(fixture.catalog.isOpen(old));
        });
    }

    @Test
    public void openStateFollowsTheVisiblePanelAndTheSidebar() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            Fixture fixture = new Fixture();
            String alpha = fixture.catalog.entries().get(0).id;
            String beta = fixture.catalog.entries().get(1).id;
            assertTrue(fixture.catalog.isOwnOpen());
            assertFalse(fixture.catalog.isOpen(alpha));
            assertTrue(fixture.catalog.open(alpha));
            assertTrue(fixture.catalog.isOpen(alpha));
            assertFalse(fixture.catalog.isOpen(beta));
            assertFalse(fixture.catalog.isOwnOpen());
            // What ClientToolbar.openPanel(null) leaves behind: the buttons, no panel.
            fixture.sidebar.show(null);
            assertFalse(fixture.catalog.isOpen(alpha));
            assertFalse(fixture.catalog.isOwnOpen());
            // A hidden sidebar shows nothing, whichever panel it would reopen on.
            fixture.sidebar.show(fixture.alpha.getWrappedPanel());
            fixture.sidebar.setVisible(false);
            assertFalse(fixture.catalog.isOpen(alpha));
            // Two visible panels (before RuneLite's first layout) count as neither being open.
            fixture.sidebar.setVisible(true);
            fixture.beta.getWrappedPanel().setVisible(true);
            assertFalse(fixture.catalog.isOpen(alpha));
            assertFalse(fixture.catalog.isOpen(beta));
        });
    }

    @Test
    public void removedPanelIsNotOpenedAndRecreatedPanelIs() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            Fixture fixture = new Fixture();
            String id = fixture.catalog.entries().get(1).id;
            fixture.sidebar.unregister(fixture.beta);
            assertFalse(fixture.catalog.open(id));
            assertTrue(fixture.sidebar.opened.isEmpty());
            BetaPanel replacement = new BetaPanel();
            fixture.sidebar.register(replacement, BetaPanel.class.getName());
            assertTrue(fixture.catalog.entries().get(1).available);
            assertTrue(fixture.catalog.open(id));
            assertTrue(replacement.getWrappedPanel().isVisible());
        });
    }

    @Test
    public void aHiddenSidebarOpensOnTheFavorite() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            Fixture fixture = new Fixture();
            String beta = fixture.catalog.entries().get(1).id;
            fixture.sidebar.setVisible(false);
            assertFalse(fixture.catalog.isOwnOpen());
            assertTrue(fixture.catalog.open(beta));
            assertTrue(fixture.sidebar.isVisible());
            assertTrue(fixture.catalog.isOpen(beta));
        });
    }

    @Test
    public void ambiguousPanelsAreNotOpened() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            Fixture fixture = new Fixture();
            String id = fixture.catalog.entries().get(0).id;
            fixture.sidebar.register(new AlphaPanel(), "alpha-2");
            assertFalse(fixture.catalog.entries().get(0).available);
            assertFalse(fixture.catalog.open(id));
            assertTrue(fixture.sidebar.opened.isEmpty());
        });
    }

    @Test
    public void aPanelWithItsOwnIdIsReportedAndThenListedUnavailable() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            Fixture fixture = new Fixture();
            GammaPanel gamma = new GammaPanel();
            // Like DevTools' test panels: RuneLite knows this button by an id that is not its class name.
            fixture.sidebar.register(gamma, "devtools1");
            PanelCatalog.Entry entry = fixture.catalog.entries().get(2);
            assertEquals(GammaPanel.class.getName(), entry.id);
            assertTrue(entry.available);
            assertFalse(fixture.catalog.open(entry.id));
            assertEquals(Arrays.asList(GammaPanel.class.getName()), fixture.sidebar.opened);
            assertFalse(gamma.getWrappedPanel().isVisible());
            assertTrue(fixture.catalog.isOwnOpen());
            assertFalse(fixture.catalog.entries().get(2).available);
            // Other panels are unaffected.
            assertTrue(fixture.catalog.open(fixture.catalog.entries().get(0).id));
        });
    }

    @Test
    public void aPanelJustAddedAndStillVisibleDoesNotFailAnOpen() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            Fixture fixture = new Fixture();
            String alpha = fixture.catalog.entries().get(0).id;
            // RuneLite adds a panel visible and hides it only at its next layout.
            fixture.sidebar.add(new GammaPanel().getWrappedPanel());
            assertTrue(fixture.catalog.open(alpha));
            assertTrue(fixture.catalog.entries().get(0).available);
        });
    }

    @Test
    public void otherLayoutsAndStrayChildrenAreHandled() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            Fixture fixture = new Fixture();
            fixture.sidebar.add(new JPanel());
            assertEquals(2, fixture.catalog.entries().size());
            JPanel elsewhere = new JPanel();
            elsewhere.add(new OwnPanel().getWrappedPanel());
            PanelCatalog unsupported = new PanelCatalog(elsewhere.getComponent(0), id -> { });
            assertThrows(IllegalStateException.class, unsupported::entries);
            PanelCatalog notAdded = new PanelCatalog(new OwnPanel().getWrappedPanel(), id -> { });
            assertThrows(IllegalStateException.class, notAdded::isOwnOpen);
        });
    }

    @Test
    public void titlesComeFromRuneLitesNamesOrTheClassName()
    {
        assertEquals("Configuration", PanelCatalog.title("net.runelite.client.plugins.config.TopLevelConfigPanel"));
        assertEquals("XP Tracker", PanelCatalog.title("net.runelite.client.plugins.xptracker.XpPanel"));
        assertEquals("Quest Helper", PanelCatalog.title("com.questhelper.panel.QuestHelperPanel"));
        assertEquals("Inventory Setups", PanelCatalog.title("inventorysetups.ui.InventorySetupsPluginPanel"));
        assertEquals("GP Per Xp", PanelCatalog.title("com.example.GPPerXpSidePanel"));
        assertEquals("Panel", PanelCatalog.title("com.example.Panel"));
        assertEquals("Inner", PanelCatalog.title("com.example.Outer$InnerPanel"));
        assertEquals("Foo", PanelCatalog.title("com.example.FooPlugin$1"));
        assertEquals("Foo", PanelCatalog.title("com.example.FooPlugin$2LocalPanel"));
        assertEquals("Foo", PanelCatalog.title("com.example.FooPanel$"));
    }

    @Test
    public void sharedNamesGetTheirPackage() throws Exception
    {
        SwingUtilities.invokeAndWait(() ->
        {
            Fixture fixture = new Fixture();
            fixture.sidebar.register(new com.sidebarfavorites.other.AlphaPanel(), null);
            List<PanelCatalog.Entry> entries = fixture.catalog.entries();
            assertEquals("Alpha (sidebarfavorites)", entries.get(0).title);
            assertEquals("Beta", entries.get(1).title);
            assertEquals("Alpha (other)", entries.get(2).title);
        });
    }

    @Test
    public void accessOffTheSwingThreadIsRejected()
    {
        assertThrows(IllegalStateException.class, PanelCatalog::requireEdt);
    }

    /**
     * Behaves like RuneLite 1.13.10's Sidebar: a button column that is always visible, every panel's wrapper a child,
     * only the open one visible, and openPanel looking the button up by its registered id (the panel's class name
     * unless the button has its own id), showing a hidden sidebar and ignoring an id it does not know.
     */
    static final class FakeSidebar extends JComponent
    {
        final JPanel buttons = new JPanel();
        final Map<String, Component> registered = new HashMap<>();
        final List<String> opened = new ArrayList<>();

        FakeSidebar()
        {
            add(buttons);
        }

        void register(PluginPanel panel, String id)
        {
            registered.put(id == null ? panel.getClass().getName() : id, panel.getWrappedPanel());
            add(panel.getWrappedPanel());
            panel.getWrappedPanel().setVisible(false);
        }

        void unregister(PluginPanel panel)
        {
            registered.values().remove(panel.getWrappedPanel());
            remove(panel.getWrappedPanel());
        }

        void openPanel(String id)
        {
            opened.add(id);
            Component panel = registered.get(id);
            if (panel != null)
            {
                setVisible(true);
                show(panel);
            }
        }

        void show(Component panel)
        {
            for (Component child : getComponents())
            {
                if (child != buttons)
                {
                    child.setVisible(child == panel);
                }
            }
        }
    }

    private static final class Fixture
    {
        final FakeSidebar sidebar = new FakeSidebar();
        final AlphaPanel alpha = new AlphaPanel();
        final BetaPanel beta = new BetaPanel();
        final OwnPanel own = new OwnPanel();
        final PanelCatalog catalog;

        Fixture()
        {
            sidebar.register(alpha, null);
            sidebar.register(beta, null);
            sidebar.register(own, null);
            sidebar.show(own.getWrappedPanel());
            catalog = new PanelCatalog(own.getWrappedPanel(), sidebar::openPanel, FakeSidebar.class.getName());
        }
    }

    private static final class AlphaPanel extends PluginPanel { }
    private static final class BetaPanel extends PluginPanel
    {
        BetaPanel() { super(false); }
    }
    private static final class GammaPanel extends PluginPanel { }
    private static final class OwnPanel extends PluginPanel
    {
        OwnPanel() { super(false); }
    }
}

/*
 * Copyright (c) 2026, Brettgod1355 (https://github.com/Brettgod1355)
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.sidebarfavorites;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.Icon;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.PluginPanel;

/**
 * Reads RuneLite's sidebar (1.13.10 and later) through public Swing APIs: each plugin panel is a
 * child of the sidebar, and only the open one is visible. It never changes the sidebar itself;
 * opening goes through ClientToolbar.openPanel, which RuneLite looks up by the panel's id.
 */
final class PanelCatalog
{
    static final String SIDEBAR = "net.runelite.client.ui.Sidebar";

    static final class Entry
    {
        final String id;
        final String title;
        final Icon icon;
        final boolean available;

        Entry(String id, String title, Icon icon, boolean available)
        {
            this.id = id;
            this.title = title;
            this.icon = icon;
            this.available = available;
        }
    }

    /** Names for RuneLite's own panels, as their sidebar buttons say. Anything else is named from its class. */
    private static final Map<String, String> CORE_TITLES;

    static
    {
        Map<String, String> titles = new HashMap<>();
        String core = "net.runelite.client.plugins.";
        titles.put(core + "config.TopLevelConfigPanel", "Configuration");
        titles.put(core + "devtools.DevToolsPanel", "Developer Tools");
        titles.put(core + "grandexchange.GrandExchangePanel", "Grand Exchange");
        titles.put(core + "hiscore.HiscorePanel", "Hiscore");
        titles.put(core + "info.InfoPanel", "Info");
        titles.put(core + "jagexauth.JagexAuthPanel", "Jagex Accounts");
        titles.put(core + "kourendlibrary.KourendLibraryPanel", "Kourend Library");
        titles.put(core + "loottracker.LootTrackerPanel", "Loot Tracker");
        titles.put(core + "notes.NotesPanel", "Notes");
        titles.put(core + "party.PartyPanel", "Party");
        titles.put(core + "screenmarkers.ui.ScreenMarkerPluginPanel", "Screen Markers");
        titles.put(core + "skillcalculator.SkillCalculatorPanel", "Skill Calculator");
        titles.put(core + "timetracking.TimeTrackingPanel", "Time Tracking");
        titles.put(core + "worldhopper.WorldSwitcherPanel", "World Switcher");
        titles.put(core + "xptracker.XpPanel", "XP Tracker");
        CORE_TITLES = Collections.unmodifiableMap(titles);
    }

    private final Component ownPanel;
    private final Consumer<String> openById;
    private final String sidebarClass;
    /** Panels RuneLite ignored an open for: their button has its own id, which only reflection could read. */
    private final Set<String> unopenable = new HashSet<>();

    /**
     * @param ownPanel this plugin's wrapped panel, which RuneLite adds to the sidebar
     * @param openById opens the sidebar on the panel with this id, through ClientToolbar
     */
    PanelCatalog(Component ownPanel, Consumer<String> openById)
    {
        this(ownPanel, openById, SIDEBAR);
    }

    PanelCatalog(Component ownPanel, Consumer<String> openById, String sidebarClass)
    {
        this.ownPanel = ownPanel;
        this.openById = openById;
        this.sidebarClass = sidebarClass;
    }

    /**
     * The part of a favorite's id that names its panel. Favorites saved before RuneLite 1.13.10
     * also carry the sidebar tooltip after a line break; the new sidebar has no readable tooltip,
     * and gives every panel class at most one place, so the class alone identifies a panel.
     */
    static String key(String id)
    {
        int end = id.indexOf('\n');
        return end < 0 ? id : id.substring(0, end);
    }

    static boolean same(String a, String b)
    {
        return key(a).equals(key(b));
    }

    List<Entry> entries()
    {
        Map<String, Entry> entries = new LinkedHashMap<>();
        for (Component child : sidebar().getComponents())
        {
            PluginPanel panel = panelOf(child);
            if (panel == null)
            {
                continue;
            }
            String id = panel.getClass().getName();
            // Two panels of one class could only come from custom ids; never guess which to open.
            boolean available = !entries.containsKey(id) && !unopenable.contains(id);
            entries.put(id, new Entry(id, title(id), null, available));
        }
        return distinctTitles(new ArrayList<>(entries.values()));
    }

    /** Names shared by several panels get the panel's package added, so the picker rows differ. */
    private static List<Entry> distinctTitles(List<Entry> entries)
    {
        Map<String, Integer> counts = new HashMap<>();
        for (Entry entry : entries)
        {
            counts.merge(entry.title, 1, Integer::sum);
        }
        List<Entry> result = new ArrayList<>(entries.size());
        for (Entry entry : entries)
        {
            String title = entry.title;
            int end = entry.id.lastIndexOf('.');
            if (counts.get(title) > 1 && end > 0)
            {
                title = title + " (" + entry.id.substring(entry.id.lastIndexOf('.', end - 1) + 1, end) + ")";
            }
            result.add(new Entry(entry.id, title, entry.icon, entry.available));
        }
        return result;
    }

    boolean open(String id)
    {
        Component match = find(sidebar(), id);
        if (match == null)
        {
            return false;
        }
        openById.accept(key(id));
        // RuneLite shows the sidebar and the panel at once. Another panel RuneLite has just added can still be
        // visible until its next layout, so this checks the target alone, not that it is the only one showing.
        if (match.getParent() != null && match.getParent().isVisible() && match.isVisible())
        {
            return true;
        }
        unopenable.add(key(id));
        return false;
    }

    /** True while the sidebar is showing this favorite's panel. */
    boolean isOpen(String id)
    {
        Container sidebar = sidebar();
        Component match = find(sidebar, id);
        return match != null && shown(sidebar) == match;
    }

    /** True while the sidebar is showing this plugin's own panel. */
    boolean isOwnOpen()
    {
        return shown(sidebar()) == ownPanel;
    }

    /** The one panel the sidebar shows, or null while it shows none or only its buttons. */
    private Component shown(Container sidebar)
    {
        if (!sidebar.isVisible())
        {
            return null;
        }
        Component shown = null;
        for (Component child : sidebar.getComponents())
        {
            if (child.isVisible() && (child == ownPanel || panelOf(child) != null))
            {
                if (shown != null)
                {
                    return null;
                }
                shown = child;
            }
        }
        return shown;
    }

    private Component find(Container sidebar, String id)
    {
        String key = key(id);
        Component match = null;
        for (Component child : sidebar.getComponents())
        {
            PluginPanel panel = panelOf(child);
            if (panel != null && panel.getClass().getName().equals(key))
            {
                if (match != null)
                {
                    return null;
                }
                match = child;
            }
        }
        return match;
    }

    /** The plugin panel a sidebar child wraps, or null for this plugin's own panel and anything else. */
    private PluginPanel panelOf(Component child)
    {
        if (child == ownPanel)
        {
            return null;
        }
        PluginPanel panel = findPanel(child);
        return panel != null && panel.getWrappedPanel() == child ? panel : null;
    }

    private Container sidebar()
    {
        requireEdt();
        Container sidebar = ownPanel.getParent();
        if (sidebar == null || !sidebarClass.equals(sidebar.getClass().getName()))
        {
            throw new IllegalStateException("The sidebar layout is not supported.");
        }
        return sidebar;
    }

    static String title(String className)
    {
        String known = CORE_TITLES.get(className);
        if (known != null)
        {
            return known;
        }
        String name = className.substring(className.lastIndexOf('.') + 1);
        // An anonymous or local class (Outer$1, Outer$1Local) is named after the class around it.
        String[] parts = name.split("\\$");
        name = parts[0];
        for (String part : parts)
        {
            if (!part.isEmpty() && !Character.isDigit(part.charAt(0)))
            {
                name = part;
            }
        }
        if (name.isEmpty())
        {
            name = className;
        }
        String bare = name.replaceFirst("((Plugin)?(Side)?Panel|Plugin)$", "");
        if (!bare.isEmpty())
        {
            name = bare;
        }
        String spaced = name.replaceAll("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])", " ").trim();
        return spaced.length() > 64 ? spaced.substring(0, 64) : spaced;
    }

    private static PluginPanel findPanel(Component root)
    {
        Deque<Component> pending = new ArrayDeque<>();
        pending.add(root);
        int visited = 0;
        while (!pending.isEmpty() && ++visited <= 256)
        {
            Component component = pending.removeFirst();
            if (component instanceof PluginPanel)
            {
                return (PluginPanel) component;
            }
            if (component instanceof Container)
            {
                for (Component child : ((Container) component).getComponents())
                {
                    pending.addLast(child);
                }
            }
        }
        return null;
    }

    static void requireEdt()
    {
        if (!SwingUtilities.isEventDispatchThread())
        {
            throw new IllegalStateException("Panel access must be on the Swing event thread.");
        }
    }
}

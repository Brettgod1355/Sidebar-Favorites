# Implementation notes

## Boundary of the feature

Sidebar Favorites owns one ordinary `PluginPanel` and navigation button. All
favorites sorting and dragging happen inside that panel. `ClientToolbar` is used
to add/remove our own navigation button and open it for hotkey navigation.
Its priority is `Integer.MAX_VALUE` by default (Bottom), or `Integer.MIN_VALUE`
when the user chose Top before 1.0.6. Since RuneLite 1.13.10 that priority only
places the button the first time: RuneLite keeps a button's place (and saves it
once the player drags any icon), and removing and re-adding the button would close
the open panel. So 1.0.6 hides the setting and never re-adds the button.

Since RuneLite 1.13.10 the sidebar is RuneLite's `Sidebar` component (it replaced
the `JTabbedPane`). Every plugin's wrapped panel is one of its children, and only the
open panel is visible. The catalog takes the parent of our own wrapped panel, checks
that it is that `Sidebar`, and reads the other children: each one whose
`PluginPanel.getWrappedPanel()` is that child is a panel, identified by the
`PluginPanel`'s class name, which is the id RuneLite itself gives a navigation button
without one. The new sidebar draws its buttons itself, so tooltips and icons are not
readable: the picker names RuneLite's own panels from a fixed list of their button
names, and other panels from their class name ("QuestHelperPanel" is "Quest Helper").
Favorites saved before 1.13.10 stored the class name, a line break and the tooltip; only
the class name is compared, and their saved names are kept.

Opening a shortcut rescans, then calls RuneLite's public `ClientToolbar.openPanel` with a
`NavigationButton` that carries only that id; it is never added to the toolbar. RuneLite
looks the id up among its registered buttons and opens that panel the same way a click
on its icon does, revealing the sidebar if it was hidden; an id it does not know is
ignored. That happens when a plugin gave its button its own id (1.13.10's `id(...)`,
only DevTools' test panels in RuneLite itself), which cannot be read without
reflection: the catalog sees the panel stay hidden, reports the open as failed and
lists that panel as unavailable until the plugin restarts. Picker names shared by
several panels get the panel's package in brackets. Two plugins that used one panel
class are told apart only by the tooltip, which the new sidebar hides, so a favorite
saved for either opens whichever registered first (RuneLite keeps only one). The plugin writes nothing to the
sidebar component itself.
Pressing a shortcut while its panel is already showing calls RuneLite's public
`ClientToolbar.openPanel(null)`, which selects no panel: the same result as clicking
the open panel's icon or RuneLite's plugin panel toggle key, so the panel closes and
the icon strip stays. The plugin never changes the sidebar component to do it, and
never hides the sidebar. The "Hotkeys also close" setting (`hotkeysClose`, on by
default) turns the close off, so a second press does nothing.
No replacement navigation buttons are made for other plugins.

The catalog retains no references to other plugins' panels between operations.
Refresh runs when Favorites activates, when the picker opens, and after plugin
or configuration events. We attach no listeners to the shared sidebar.
Unknown structures and ambiguous identifiers are not opened.

## Persistence and lifecycle

The ordered favorites are JSON under `sidebarfavorites.favoritesV1`, managed by
RuneLite's `ConfigManager`. Format version 2 stores panel identifiers, display names, key codes, and
modifier masks. Version 1 is read with unassigned hotkeys.
Disabled panels retain their position. Reloading a profile replaces the displayed
list; stale edits are refused if the loaded settings no longer match storage.
Malformed or newer data is preserved until the user explicitly resets it.

Config/profile events invalidate the current view before queuing its refresh.
Callbacks from an earlier plugin session are ignored after shutdown/restart.
Shutdown removes our own navigation button, unregisters the main and favorite
hotkey listeners, and releases the panel/catalog. The settings view uses the same
ConfigManager keys as native configuration; per-favorite bindings stay in the
favorites document.

After an update, `WhatsNew` decides one chat line at startup, before anything is
saved: it is said only when the hidden `lastVersion` differs from `WhatsNew.VERSION`,
the note is not empty, Say when updated (`updateMessage`, on by default) is on,
and the profile has at least one saved favorite (versions
before 1.0.5 stored no version). The line is queued on the first game tick after
login and `lastVersion` is written then; with nothing to say it is written at startup.

## Reused work and review context

The public component discovery and build setup adapt Sidebar Organizer. Its
UI-delegate replacement and native-toolbar drag/reorder code are not included.
The previous implementation helped identify the need for stable identifiers,
restart persistence, missing-panel handling, and drag/click separation.

The Plugin Hub maintainer declined shared client UI/toolbar modifications in
[runelite/plugin-hub#16377](https://github.com/runelite/plugin-hub/pull/16377).
This separate favorites panel is a different feature, but its use of shared sidebar
discovery and opening still needs review. No Plugin Hub acceptance is implied.

Relevant upstream source:

- [ClientToolbar](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/ui/ClientToolbar.java)
- [ClientUI](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/ui/ClientUI.java)
- [Sidebar](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/ui/Sidebar.java)
- [NavigationButton](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/ui/NavigationButton.java)
- [PluginPanel](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/ui/PluginPanel.java)

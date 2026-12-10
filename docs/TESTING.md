# Testing

## Recorded result

On 2026-09-14, [GitHub Actions run 34908177299](https://github.com/Brettgod1355/Sidebar-Favorites/actions/runs/34908177299)
built the plugin JAR and passed **all 20 tests on both Java 11 and Java 17**.
The tested code commit is `e5d8e48b1820c4a01dd4e48d6c5a732c6b3f28e8`.
The build used the current RuneLite release dependency; release metadata at the
time identified version `1.12.38`.

The local workspace could not download the Gradle distribution, so the complete
Gradle build/test results come from GitHub Actions.

On 2026-09-15, Windows development-client testing was reported as working well.
The original screenshot showed five favorites, the gold star near the end of the
sidebar, and the corrected full-width Remove button. It has been replaced in the
README by current screenshots of the main, Add, Edit, and settings views.
This is an overall user report; individual edge-case checks below remain open
until explicitly confirmed. The footer fix also passed Java 11/17 CI in
[run 34917986179](https://github.com/Brettgod1355/Sidebar-Favorites/actions/runs/34917986179).

## Automated coverage

The test suite exercises saved order and JSON round trips, malformed/newer settings,
stale edits across profile/configuration changes, and failed writes. Swing tests
exercise a stand-in for RuneLite 1.13.10's `Sidebar` (every panel a child, only the
open one visible) with wrapped/unwrapped plugin panels, panel removal/recreation,
duplicate identities, ids the toolbar does not know, favorites saved before 1.13.10,
and opening without adding, removing or reordering the sidebar's children. The real
`Sidebar` is package-private, so only a live client checks the real one.

Additional tests cover the add/search picker, unavailable favorites, and local
click/drag behavior. Headless drag tests invoke the plugin's own mouse listeners;
they do not simulate the operating system's complete mouse event pipeline.

GitHub Actions builds/tests against the current RuneLite release on Java 11 and 17.
See the repository's Actions tab for the result of each commit.

## Manual development-client checklist

These checks still require a live RuneLite client. Results from Sidebar Organizer
do not count as validation of this new plugin.

- [ ] The gold star defaults to the bottom. *(Sidebar position was retired in 1.0.6; see below.)*
- [ ] Assign/change/clear Open Favorites hotkey; verify opening from the game and login screen, and no handling after disabling the plugin.
- [ ] With the client at the top of the screen, opening Favorites as the first panel after launch does not stretch the window.
- [ ] Add favorites shows enabled plugins that have sidebar panels.
- [ ] Searching and adding several panels saves the intended shortcuts.
- [ ] Clicking each favorite opens the correct original panel.
- [ ] Grabbing/dragging reorders favorites without opening a panel.
- [ ] Grip selection plus Up/Down/Remove works at both ends of the list.
- [ ] Restarting RuneLite preserves favorites and their order.
- [ ] Disabling and re-enabling a target plugin preserves its favorite/position.
- [ ] Disabling and re-enabling Sidebar Favorites preserves its saved list.
- [ ] Switching RuneLite configuration profiles shows each profile's favorites.
- [ ] Native panel activation, navigation history, and keyboard navigation work.
- [ ] Resizing the client and switching sidebar column counts works.
- [ ] Scroll/drag works with more favorites than fit in the panel.

The automated suite does not establish Plugin Hub approval or cover every
third-party panel and operating system.

## Settings view and individual hotkeys

Live checks pending for this update:
- [ ] Gear opens settings; changes in either interface appear in the other.
- [ ] Profile changes update settings and cancel pending key capture.
- [ ] Per-favorite keybind survives restart, move, and disable/re-enable.
- [ ] Duplicate shortcuts are refused, including the main shortcut.
- [ ] Native settings conflicts give the main shortcut precedence.
- [ ] Removed/unavailable favorites do not consume shortcuts.
- [ ] Pressing a favorite's shortcut while its panel is showing closes the panel and leaves the icon strip; pressing it again reopens it.
- [ ] Pressing a favorite's shortcut while another panel is showing switches to the favorite instead of closing anything.
- [ ] The Open Favorites shortcut closes Favorites when Favorites is showing.
- [ ] With the sidebar hidden (Ctrl+F11), a shortcut opens the sidebar to its panel.
- [ ] Updating from 1.0.4 with saved favorites says "Sidebar Favorites updated to 1.0.5: ..." once in game chat after login; logging out and in again says nothing.
- [ ] A fresh install, or a profile with no favorites, says nothing in chat.
- [ ] With Say when updated off (Chat messages section, or the gear view), an update says nothing in chat; turning it back on later does not repeat that version's line.
- [ ] With Hotkeys also close turned off (in either settings view), a second press leaves the panel open; turning it back on restores closing.

Saved favorites now use format version 2 with key codes and modifiers. Version 1
is read without bindings and upgraded on the next edit. Older plugin versions
will treat version 2 as unreadable rather than overwriting the saved list.

## RuneLite 1.13.10 sidebar (1.0.6)

RuneLite 1.13.10 replaced the tabbed sidebar, and 1.0.5 then showed every favorite as
unavailable. Live checks pending for 1.0.6:
- [ ] Favorites saved before the update show as available, with their saved names and no icons.
- [ ] Clicking each favorite opens the correct panel, including after dragging icons to a new order in RuneLite's sidebar.
- [ ] A favorite's hotkey opens its panel from a hidden sidebar (Ctrl+F11), from the icon strip, and from another panel; pressing it again closes the panel and leaves the icon strip.
- [ ] The Add picker lists enabled panels by sensible names (Configuration, XP Tracker, Quest Helper, ...), and adding one saves it.
- [ ] A panel whose icon is in RuneLite's overflow menu opens from its favorite.
- [ ] Disabling a target plugin marks its favorite unavailable; re-enabling it makes it usable again.
- [ ] Updating from 1.0.5 with saved favorites says "Sidebar Favorites updated to 1.0.6: ..." once in game chat after login.
- [ ] The gear view has no Sidebar position control; a profile that chose Top before still gets the star at the top the first time 1.13.10 places it.
- [ ] A DevTools "Add panel" test panel saved as a favorite says it cannot be opened, then shows as unavailable in Add.

## Current preview screenshots

On 2026-09-15, the user reported the current experience as great and supplied
four live-client screenshots for the README. They show the favorites list with
hotkey labels and scrolling, the Add picker, Edit controls, and settings.
Screenshots demonstrate those UI states; they do not independently establish
every lifecycle, profile-switching, or hotkey behavior in the checklist.

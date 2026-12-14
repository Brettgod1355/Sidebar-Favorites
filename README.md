# Sidebar Favorites

[![Plugin Hub installs](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fbrettgod1355.github.io%2Fhub-installs%2Fdata%2Fbadges.json&query=%24.counts%5B%27sidebar-favorites%27%5D&label=installs&color=dc8a00)](https://runelite.net/plugin-hub/show/sidebar-favorites)

**Your favorite panels. Your order. Your shortcuts.**

Keep the RuneLite panels you use most in one convenient list. Add favorites,
arrange them your way, and open a panel with a click or a custom hotkey.

Look for the **gold star** on the sidebar. It starts at the bottom so you always
know where to find it; drag it anywhere in RuneLite's sidebar, like any other icon,
and RuneLite keeps it there.

![Main favorites list showing panel names, saved hotkeys, and a scrollbar](https://raw.githubusercontent.com/Brettgod1355/Sidebar-Favorites/main/docs/images/favorites-main.png)

## Build your list

Click **Add**, search for a panel, and click its green **+**. The picker stays
open so you can add several favorites in one go. Click **Back** when you're done.

Your list shows each panel's name and assigned hotkey. Click a favorite
to open its original panel; use the gold star or your Open Favorites hotkey to return.
Long lists scroll automatically.

![Add view with searchable panels and green plus buttons](https://raw.githubusercontent.com/Brettgod1355/Sidebar-Favorites/main/docs/images/favorites-add.png)

## Make it your own

Click **Edit** to organize your favorites without opening their panels.

- **Reorder:** drag and drop, or select a favorite and use **Up / Down**.
- **Remove:** click the red **×**, or select a favorite and click **Remove**.
- **Assign a hotkey:** select a favorite, click its hotkey field below the list,
  and press your preferred combination. **Clear** removes the binding; **Escape** cancels capture.

Click **Done** to return to your list. Hotkeys stay visible on the main screen,
so you can learn them as you go. They can only be changed in Edit mode.

![Edit view showing drag grips, red remove buttons, movement controls, and the selected favorite's hotkey field](https://raw.githubusercontent.com/Brettgod1355/Sidebar-Favorites/main/docs/images/favorites-edit.png)

## Keep Favorites within reach

The **gear** beside Add and Edit opens your settings. These are the same saved
settings shown in RuneLite's plugin configuration, so you can use either interface.

| Setting | What it does | Default |
| --- | --- | --- |
| **Show instructions** | Hide the help text to leave more room for favorites. | On |
| **Open Favorites hotkey** | Open your favorites list with a custom shortcut. | Not set |
| **Hotkeys also close** | Press a shortcut again to close the panel it opened. Turn off to have shortcuts only open panels. | On |
| **Say when updated** (Chat messages) | One line in chat the first time you log in after an update, saying what's new. | On |

Try **Ctrl+F**, **Ctrl+Shift+F**, or **Alt+F**, or choose your own combination.
The main shortcut opens Favorites; individual shortcuts open their assigned panels.
Press the same shortcut again to close that panel; the sidebar icons stay in place
(turn off **Hotkeys also close** if you'd rather shortcuts only open panels).
Hotkeys work while the game has keyboard focus, including at the login screen, so
after clicking inside a panel, click the game before pressing a shortcut again.
To hide the whole sidebar, use RuneLite's own **Sidebar toggle key** (Ctrl+F11 by default).
Choose bindings that don't conflict with your other plugins.

![Settings view with the instructions toggle and customizable Open Favorites hotkey](https://raw.githubusercontent.com/Brettgod1355/Sidebar-Favorites/main/docs/images/favorites-settings.png)

## Saved the way you left it

Your favorites, order, and hotkeys are saved with your active **RuneLite configuration
profile** and survive restarts. Disable a plugin and its favorite stays saved as
unavailable; enable it again and the shortcut becomes usable when its panel returns.
Removing a favorite also removes its hotkey.

## Good to know

- Favorites opens existing sidebar panels. It does **not rearrange RuneLite's native sidebar icons**.
- The Add picker lists enabled plugins with available sidebar panels. Plugins without
  panels and utility buttons cannot be added.
- The **Sidebar position** setting is gone since 1.0.6: RuneLite 1.13.10 lets you drag sidebar icons and keeps
  each one where you put it. A Top choice made before still decides where the star first appears.
- RuneLite 1.13.10's new sidebar does not let other plugins see panel icons, so favorites
  show names only. Panels added before 1.13.10 keep the names they were saved with; newer
  ones are named after RuneLite's own buttons or, for Plugin Hub panels, after the panel itself.
- After an update, one line in game chat says what's new, once, if you have saved favorites.
  Turn off **Say when updated** to never see it.
- Duplicate shortcut assignments within Favorites are rejected. If a conflicting main
  shortcut is assigned through RuneLite's settings, the main shortcut takes precedence.
  Unavailable favorites do not activate their shortcuts.
- If a plugin changes its panel identity, remove the unavailable favorite and add it again.

## Feedback

Found a bug or have an idea? [Open an issue](https://github.com/Brettgod1355/Sidebar-Favorites/issues) on GitHub.
Or join the [Discord](https://discord.gg/c85DK83jWx) to ask a question, make a suggestion or report a bug.
Both are one click away: the buttons beside the panel's title open them.

## License

[BSD 2-Clause](https://github.com/Brettgod1355/Sidebar-Favorites/blob/main/LICENSE) — free to use, modify, and redistribute under the license terms.
See [third-party notices](https://github.com/Brettgod1355/Sidebar-Favorites/blob/main/THIRD_PARTY_NOTICES.md) for attribution.

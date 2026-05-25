# Stardew Auto Fisher

A clean, premium, 100% client-sided Minecraft Forge mod for **1.20.1** that combines a dynamic hotbar-scanning auto-fishing bot with a perfect Stardew Fishing minigame auto-player.

Designed to enhance and automate fishing without clobbering minigame interactions or vanilla mechanics.

---

## 🌟 Key Features

*   **100% Client-Side**: Fully transparent to servers (`clientSideOnly=true` in `mods.toml`). You can use it to automate your fishing on any standard vanilla, modded, or multiplayer server without the server requiring the mod.
*   **Zero Minigame Clobbering**: Intelligently detects if the Stardew Fishing `FishingScreen` minigame is active. It suspends raw click inputs, yielding control to the perfect minigame auto-play mixin to prevent any interface conflicts.
*   **Dynamic Hotbar Scanning**: Scans slots `0` through `8` for a `FishingRodItem` and automatically selects/uses it. **No more hotbar slot 8 restrictions!**
*   **Vanilla Bite Fallback**: Automatically tracks vanilla bite animations (`FishingHook.biting`) and reels in/recasts if the Stardew minigame fails to trigger.
*   **Treasure Chest Grab**: Automatically redirects target coordinates to capture bonus treasure chests once minigame progress passes **80%**, maximizing your premium bonus loot.
*   **Customizable HUD Overlay**: A beautiful drag-and-drop HUD overlay showing the bot's enabled status, complete with an in-game editor (similar to `auto_quick_loot`'s HUD system).

---

## 🎮 Keybindings & Controls

*   **`V` (Default)**: Toggle the Auto-Fishing Bot on and off.
*   **HUD Repositioning**: Bind a key in your standard controls options to open the drag-to-reposition screen and place the HUD notice anywhere on your viewport.

---

## 🛠️ Compilation & Development

Built on Minecraft Forge **47.3.0** with SpongePowered Mixins.

To compile a fresh reobfuscated release:
```bash
./gradlew build
```
The automated build task will compile, obfuscate, and publish the final JAR directly into your:
*   📁 **`releases/`** directory.

---

## 📄 Credits

*   **Author**: Created by `@im_spot` (Spot)
*   **Baseline Inspiration**: Powered by combined and optimized mechanics from the `giacomos_fishing_bot` and `autofish-addon` mods.

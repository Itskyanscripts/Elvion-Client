# Elvion Client — Bedrock Behavior Pack

**Creator:** KyanziMC  
**Target:** Minecraft Bedrock 1.26+ (uses the stable Script API modules declared in the manifest).

## Current build

This is a functional in-world prototype using the supported Bedrock Script API. Use a compass to open the launcher.

Included:
- Startup app selector with an explicit **LAUNCH** action
- Coordinate Finder with refresh
- Waypoint Book with up to 30 saved locations per player (stored as a player dynamic property)
- Quick Status screen

## Install and test

1. Download the `.mcpack` artifact from the latest successful [GitHub Actions build](https://github.com/Itskyanscripts/Elvion-Client/actions).
2. Open the downloaded file with Minecraft Bedrock to import it.
3. Create or edit a world and enable **Elvion Client** under Behavior Packs.
4. Enter the world and use a compass to open the launcher.
5. For multiplayer testing, enable the pack on a world/server where you have permission to add behavior packs. A normal remote server does not let a client install a behavior pack just for itself.

## Important UI limitation

The current build uses Bedrock's supported form UI. Forms open as Minecraft menus; they are **not** WClient-style floating, draggable overlays. A true client-side overlay requires a compatible resource-pack UI implementation and device/version testing. This build does not claim to provide that overlay yet.

## Safety and compatibility

- Features are limited to supported world utilities and visible, non-invasive UI.
- No anti-cheat bypass, process injection, memory editing, packet spoofing, hidden-player/base detection, or automated PvP cheats are included.
- Test on the exact Minecraft version and device before distributing; API compatibility can vary between releases.

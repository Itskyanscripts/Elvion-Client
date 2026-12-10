# Elvion Client — Bedrock Behavior Pack

**Creator:** KyanziMC  
**Target:** Minecraft Bedrock 1.26+ (uses the stable Script API modules declared in the manifest).

## Current build

This is the first functional in-world prototype. It uses the supported Bedrock Script API and opens its launcher when a player uses a compass.

Included:
- Elvion launcher with an app selector
- Coordinate Finder
- Waypoint Book (saved for the current play session)
- Quick Status screen

## Install and test

1. Download the repository as a ZIP, or package the `behavior_pack` folder as a `.mcpack`.
2. Import it into Minecraft Bedrock.
3. Create or edit a world and enable **Elvion Client** under Behavior Packs.
4. Enter the world and use a compass to open the launcher.
5. If Minecraft prompts you to enable required creator/script features, follow the prompt for that world.

## Notes

- Waypoints are currently stored in memory and reset when the world session ends.
- The launcher uses Bedrock's supported form UI, so it is a functional prototype rather than a custom floating overlay.
- No process injection, memory editing, packet spoofing, hidden-player/base detection, or automated PvP cheats are included.
- Test on the exact Minecraft version and device before distributing; API compatibility can vary between releases.

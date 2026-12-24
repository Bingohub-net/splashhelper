# Splash Helper

This is a Fabric 26.3 mod with features for splashers.

Splash Helper is a client-side Hypixel SkyBlock mod with tools for selecting
hubs and creating custom splash messages.

![Hub Selector preview](docs/hub-selector-preview.png)

## Features

### Hub Selector

- Finds and highlight the hub with the fewest players
- Supports Hub and Dungeon hub
- Warns about restarting hubs
- Clicking a hub copies its splash message to the clipboard
- Press **H** to send the selected hub to `bingoparty` (`/msg bingoparty !p hub <number> (<server>)`)
- The party-message keybind can be changed in Minecraft's Controls settings

### Splash message builder

- Create your own custom splash message with a template
- Fill it with hub, server, username, dungeon, and ping details
- Copy the completed message with `/splashhub <number>`
- Open `splashmessage.txt` or its containing folder with `/splashmessage`

## Installation

1. Install Minecraft `26.3`, Fabric Loader, Fabric API, and Java `25`.
2. Put the built jar in your Fabric `mods` folder.
3. Open the Hypixel Hub Selector and click a hub to copy its splash message, or run `/splashhub <number>`.
4. Click a hub to select it, then press **H** to send its details to the party.

## Configuration

The mod creates this template automatically:

```text
.minecraft/config/splashhelper/splashmessage.txt
```

Edit the file to customize the generated message. Supported placeholders are
`{hub}`, `{dungeon?}`, `{server}`, `{username}`, `{bbping}`, `{bscping}`,
`{spaping}`, `{iodping}`, and `{jbaping}`.

## Project structure

```text
.
├── src/main/java/com/splashhelper/  # Mod source code
├── src/main/resources/               # Fabric metadata and assets
├── docs/                             # Documentation images
├── build.gradle                      # Gradle build configuration
├── gradle.properties                 # Project versions and settings
└── settings.gradle                   # Gradle project settings
```

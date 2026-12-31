# Spawner Addon

A [Meteor Client](https://meteorclient.com) addon with two modules for mob spawners: find the ones you want, and mine them with the right pickaxe.

## Modules

### spawner-esp (Render)

Highlights mob spawners through walls. You choose which mobs to show, such as only zombie or only spider spawners.

| Setting | What it does | Default |
|---|---|---|
| `mobs` | Which spawners are shown | Zombie |
| `tracers` | Draws a line to each matching spawner | On |
| `shape-mode` | Draws the box sides, edges or both | Both |
| `side-color` | Color of the box sides | See-through green |
| `line-color` | Color of the box edges and tracers | Green |

### spawner-silk-touch (Player)

Switches to a Silk Touch pickaxe when you start mining a spawner, even if you are holding another pickaxe. The Silk Touch pickaxe must be in your hotbar.

| Setting | What it does | Default |
|---|---|---|
| `swap-back` | Returns to your previous item afterwards | On |
| `protect-spawners` | Stops you mining a spawner without a Silk Touch pickaxe in your hotbar | On |

> **Note:** In unmodified Minecraft, a spawner does not drop, even with Silk Touch. This module is only useful on servers that add that feature.

## Requirements

- Minecraft 26.4.1
- Fabric Loader 0.20.1 or newer
- Meteor Client for 26.4.1

## Building

You need JDK 25.

```bash
git clone https://github.com/TT-bs-acme/spawner-addon.git
cd spawner-addon
./gradlew build
```

On Windows, use `.\gradlew build`. The jar is created in `build/libs`.

## Installing

1. Install Fabric Loader and Meteor Client.
2. Copy the addon jar into your `mods` folder.
3. Start the game and press **Right Shift** to open the Meteor menu.

## Limitations

- Only spawners in chunks your game has loaded can be shown.
- Trial spawners are not supported.
- Some servers do not allow client mods like this. Check the rules before using it.

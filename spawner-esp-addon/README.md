# Spawner ESP (Meteor Client addon)

Shows the mob spawners you pick through walls.

## Get the jar

1. Make a new GitHub repository.
2. Upload everything inside this folder, including the hidden `.github` folder.
3. Open the Actions tab and wait for "Build" to finish.
4. Download `spawner-esp-mc26.4.1`, and unzip it.

Or, with JDK 25 installed, run `./gradlew build` here (builds 26.4.1). The jar is in `build/libs`.

## Use

1. Put the jar in your `mods` folder next to Fabric Loader and Meteor Client.
2. In the Meteor menu, open Render > spawner-esp.
3. Next to "mobs", choose the mobs you want to see, then turn the module on.

Only spawners in chunks your game has loaded can be shown. Trial spawners are not included.

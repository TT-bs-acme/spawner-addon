package com.example.spawneresp;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Modules;

public class SpawnerEspAddon extends MeteorAddon {
    @Override
    public void onInitialize() {
       Modules.get().add(new SpawnerEsp());
       Modules.get().add(new SpawnerSilkTouch());
    }

    @Override
    public String getPackage() {
        return "com.example.spawneresp";
    }
}

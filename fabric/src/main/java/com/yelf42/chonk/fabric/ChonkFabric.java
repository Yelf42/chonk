package com.yelf42.chonk.fabric;

import com.yelf42.chonk.registry.ModCommands;
import net.fabricmc.api.ModInitializer;

import com.yelf42.chonk.Chonk;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;

public final class ChonkFabric implements ModInitializer {
    @Override
    public void onInitialize() {


        if (FabricLoader.getInstance().isModLoaded("fabric-command-api-v2")) {
            CommandRegistrationCallback.EVENT.register(ModCommands::register);
        }

        Chonk.init();
    }
}

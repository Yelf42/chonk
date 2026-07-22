package com.yelf42.chonk.neoforge;

import com.yelf42.chonk.registry.ModCommands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

import com.yelf42.chonk.Chonk;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(Chonk.MOD_ID)
public final class ChonkNeoForge {

    public static IEventBus eventBus;
    public ChonkNeoForge(IEventBus eventBus, Dist dist) {
        ChonkNeoForge.eventBus = eventBus;

        NeoForge.EVENT_BUS.addListener(this::registerCommands);

        Chonk.init();

        if (dist.isClient()) {
            eventBus.addListener(ChonkNeoForgeClient::registerBlocks);
            //eventBus.addListener(ChonkNeoForgeClient::registerBlockColors);
            //eventBus.addListener(ChonkNeoForgeClient::registerItemColors);
            eventBus.addListener(ChonkNeoForgeClient::registerEntityRenderers);
            //eventBus.addListener(ChonkNeoForgeClient::registerParticleFactories);
            //eventBus.addListener(ChonkNeoForgeClient::registerShaders);
        }
    }

    public void registerCommands(RegisterCommandsEvent event) {
        ModCommands.register(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection());
    }
}

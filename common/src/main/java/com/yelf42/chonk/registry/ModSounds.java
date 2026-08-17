package com.yelf42.chonk.registry;

import com.yelf42.chonk.Chonk;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;

import static com.yelf42.chonk.Chonk.MOD_ID;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(MOD_ID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> OSTERRA_SPLASH = register("block.osterra_splash");
    public static final RegistrySupplier<SoundEvent> VOID_CELL_PICK = register("block.void_cell.pick");


    private static RegistrySupplier<SoundEvent> register(String id) {
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(Chonk.identifier(id)));
    }

}

package com.yelf42.chonk.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

import static com.yelf42.chonk.Chonk.MOD_ID;

public class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(MOD_ID, Registries.PARTICLE_TYPE);

    public static RegistrySupplier<SimpleParticleType> SUCTION = PARTICLE_TYPES.register("suction", () -> new SimpleParticleType(false));

    public static RegistrySupplier<SimpleParticleType> OSTERRA_RIPPLE = PARTICLE_TYPES.register("osterra_ripple", () -> new SimpleParticleType(false));

}

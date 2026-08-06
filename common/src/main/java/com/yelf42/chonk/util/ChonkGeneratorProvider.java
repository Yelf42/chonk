package com.yelf42.chonk.util;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public interface ChonkGeneratorProvider {

    Map<ResourceKey<Level>, ChonkGenerator> chonk$getGenerators();

    @Nullable ChonkGenerator chonk$getGeneratorFromLevelKey(ResourceKey<Level> levelResourceKey);

    ChonkGenerator chonk$getRandomGenerator();

}

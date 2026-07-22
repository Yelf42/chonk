package com.yelf42.chonk.registry;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.yelf42.chonk.util.ChonkGenerator;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import org.jetbrains.annotations.NotNull;

public class ModCommands {

    public static void register(@NotNull CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment) {

        dispatcher.register(Commands.literal("chonkGen")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("location", BlockPosArgument.blockPos())
                        .then(Commands.argument("height", IntegerArgumentType.integer(-60, 300))
                                .then(Commands.argument("biome", ResourceArgument.resource(registryAccess, Registries.BIOME))
                                        .executes((context) -> {
                                            CommandSourceStack source = context.getSource();
                                            ServerLevel level = source.getLevel();

                                            BlockPos target = BlockPosArgument.getBlockPos(context, "location");
                                            int height = IntegerArgumentType.getInteger(context, "height");
                                            ResourceKey<Biome> biomeKey = ResourceArgument.getResource(context, "biome", Registries.BIOME).key();

                                            try {
                                                ChonkGenerator chonkGenerator = new ChonkGenerator(source.registryAccess(), 16);
                                                chonkGenerator.testGenerate(level, target, biomeKey, height);
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }

                                            return Command.SINGLE_SUCCESS;
                                        })
                                )
                        )
                )
        );
    }


}

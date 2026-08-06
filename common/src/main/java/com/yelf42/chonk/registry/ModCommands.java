package com.yelf42.chonk.registry;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.yelf42.chonk.util.ChonkGenerator;
import com.yelf42.chonk.util.ChonkGeneratorProvider;
import com.yelf42.chonk.util.ChonkInitializerType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;

public class ModCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment) {
        dispatcher.register(Commands.literal("chonkGen")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("location", BlockPosArgument.blockPos())
                        .then(Commands.argument("biome", ResourceArgument.resource(registryAccess, Registries.BIOME))
                                .then(Commands.argument("size", IntegerArgumentType.integer(5, 15))
                                        .executes((context) -> {
                                            CommandSourceStack source = context.getSource();
                                            ServerLevel level = source.getLevel();

                                            BlockPos location = BlockPosArgument.getBlockPos(context, "location");
                                            BlockPos target = new BlockPos(location.getX(), location.getY(), location.getZ());

                                            Holder<Biome> biome = ResourceArgument.getResource(context, "biome", Registries.BIOME);
                                            ResourceKey<Biome> biomeKey = biome.unwrapKey().orElseThrow();

                                            int size = IntegerArgumentType.getInteger(context, "size");

                                            try {

                                                ChonkGeneratorProvider generatorProvider = ((ChonkGeneratorProvider) level.getServer());
                                                ChonkGenerator generator = generatorProvider.chonk$getRandomGenerator();
                                                ChonkGenerator.GeneratedChonk chonk = generator.generateAsync(
                                                        level, biome, target, size,  ChonkInitializerType.PERLIN, Runnable::run
                                                ).join();

                                                for (ChonkGenerator.GeneratedChonk.PlacedBlock placed : chonk.blocks()) {
                                                    level.setBlock(chonk.placementOrigin().offset(placed.relative()), placed.state(), 3);
                                                }

                                                source.sendSuccess(() -> Component.literal("Chonk placed — biome: " + biomeKey.location()), true);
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

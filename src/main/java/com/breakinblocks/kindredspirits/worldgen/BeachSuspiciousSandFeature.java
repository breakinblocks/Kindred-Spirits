package com.breakinblocks.kindredspirits.worldgen;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.config.KindredConfig;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;

public class BeachSuspiciousSandFeature implements Feature {
    public static final ResourceKey<LootTable> LOOT_TABLE =
            ResourceKey.create(Registries.LOOT_TABLE, KindredSpirits.id("archaeology/beach_sand"));
    private static final int MAX_DEPTH = 3;

    public static final MapCodec<BeachSuspiciousSandFeature> CODEC = MapCodec.unit(BeachSuspiciousSandFeature::new);

    @Override
    public MapCodec<BeachSuspiciousSandFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        if (!KindredConfig.COMMON_SPEC.isLoaded() || !KindredConfig.COMMON.beachSuspiciousSand.get()) {
            return false;
        }

        BlockPos pos = origin.below(1 + random.nextInt(MAX_DEPTH));
        if (!level.getBlockState(pos).is(Blocks.SAND)
                || !level.getBlockState(pos.below()).isSolid()) {
            return false;
        }

        level.setBlock(pos, Blocks.SUSPICIOUS_SAND.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.getBlockEntity(pos, BlockEntityTypes.BRUSHABLE_BLOCK)
                .ifPresent(sand -> sand.setLootTable(LOOT_TABLE, pos.asLong()));
        return true;
    }
}

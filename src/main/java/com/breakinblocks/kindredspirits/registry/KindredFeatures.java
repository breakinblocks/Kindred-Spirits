package com.breakinblocks.kindredspirits.registry;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.worldgen.BeachSuspiciousSandFeature;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class KindredFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES =
            DeferredRegister.create(Registries.FEATURE_TYPE, KindredSpirits.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<BeachSuspiciousSandFeature>>
            BEACH_SUSPICIOUS_SAND = FEATURES.register("beach_suspicious_sand", () -> BeachSuspiciousSandFeature.CODEC);

    private KindredFeatures() {}
}

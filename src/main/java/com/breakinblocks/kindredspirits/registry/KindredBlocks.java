package com.breakinblocks.kindredspirits.registry;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.block.CompanionBedBlock;
import com.breakinblocks.kindredspirits.block.TrexEggBlock;
import com.breakinblocks.kindredspirits.block.WispLightBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class KindredBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(KindredSpirits.MOD_ID);

    public static final DeferredBlock<WispLightBlock> WISP_LIGHT = BLOCKS.registerBlock(
            "wisp_light",
            WispLightBlock::new,
            props -> props.noCollision()
                    .noOcclusion()
                    .noLootTable()
                    .replaceable()
                    .instabreak()
                    .noTerrainParticles()
                    .pushReaction(PushReaction.POPPED)
                    .sound(BlockSoundSets.CANDLE)
                    .lightLevel(state -> WispLightBlock.LIGHT));

    public static final DeferredBlock<TrexEggBlock> TREX_EGG = BLOCKS.registerBlock(
            "trex_egg",
            TrexEggBlock::new,
            props -> props.mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(0.5f)
                    .noOcclusion()
                    .sound(BlockSoundSets.STONE));

    public static final DeferredBlock<CompanionBedBlock> COMPANION_BED = BLOCKS.registerBlock(
            "companion_bed",
            CompanionBedBlock::new,
            props -> props.mapColor(MapColor.WOOD)
                    .strength(0.8f)
                    .noOcclusion()
                    .ignitedByLava()
                    .sound(BlockSoundSets.WOOD));

    private KindredBlocks() {}
}

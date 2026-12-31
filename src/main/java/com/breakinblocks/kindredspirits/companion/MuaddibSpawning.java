package com.breakinblocks.kindredspirits.companion;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.registry.KindredEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@EventBusSubscriber(modid = KindredSpirits.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class MuaddibSpawning {
    @SubscribeEvent
    public static void placements(RegisterSpawnPlacementsEvent event) {
        event.register(
                KindredEntities.type(CompanionSpecies.MUADDIB),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> {
                    long time = Math.floorMod(level.getLevel().getDayTime(), 24000L);
                    if (time < 11500
                            || time > 14000
                            || !level.canSeeSky(pos)
                            || !level.getBlockState(pos.below()).is(BlockTags.SAND)) return false;
                    for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-6, -2, -6), pos.offset(6, 2, 6))) {
                        if (nearby.distSqr(pos) <= 36
                                && level.hasChunkAt(nearby)
                                && level.getBlockState(nearby).is(Blocks.DEAD_BUSH)) return true;
                    }
                    return false;
                },
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private MuaddibSpawning() {}
}

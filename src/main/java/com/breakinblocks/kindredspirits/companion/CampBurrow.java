package com.breakinblocks.kindredspirits.companion;

import com.breakinblocks.kindredspirits.companion.ability.CompanionAbilities;
import com.breakinblocks.kindredspirits.registry.KindredAttachments;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public record CampBurrow(UUID traveler, GlobalPos camp, long arrivalTick) {
    public static final int PHASE_TICKS = 20;

    public static @Nullable CampBurrow begin(CompanionEntity scout, ServerPlayer owner) {
        if (!canTravel(scout, owner)) return null;
        var camp =
                scout.camp().filter(pos -> pos.dimension().equals(owner.level().dimension()));
        if (camp.isEmpty()) {
            owner.sendSystemMessage(Component.translatable("message.kindredspirits.camp_missing"));
            return null;
        }
        long arrival = owner.level().getGameTime() + PHASE_TICKS;
        owner.setData(KindredAttachments.BURROW_PHASE_END, arrival);
        scout.getNavigation().stop();
        scout.playCompanionAnim(CompanionAnimations.BURROW_IN);
        dust(owner.serverLevel(), owner);
        dust(owner.serverLevel(), scout);
        return new CampBurrow(owner.getUUID(), camp.get(), arrival);
    }

    private static boolean canTravel(CompanionEntity scout, ServerPlayer owner) {
        return owner.isAlive()
                && scout.usesAbilities()
                && scout.isBonded()
                && scout.isOwnedBy(owner)
                && scout.hasAbility(CompanionAbilities.HOMEWARD_BEAT)
                && scout.level() == owner.level()
                && scout.distanceToSqr(owner) <= 144
                && !owner.isPassenger()
                && !owner.isVehicle()
                && !scout.isPassenger()
                && !scout.isVehicle()
                && !owner.isSleeping();
    }

    public boolean tick(CompanionEntity scout) {
        var level = (ServerLevel) scout.level();
        var owner = level.getServer().getPlayerList().getPlayer(traveler);
        if (owner == null
                || !canTravel(scout, owner)
                || !level.dimension().equals(camp.dimension())
                || scout.camp().filter(camp::equals).isEmpty()
                || level.getGameTime() > arrivalTick + 1
                || owner.getData(KindredAttachments.BURROW_PHASE_END) != arrivalTick) {
            if (owner != null && owner.getData(KindredAttachments.BURROW_PHASE_END) == arrivalTick)
                owner.removeData(KindredAttachments.BURROW_PHASE_END);
            return true;
        }
        if (level.getGameTime() < arrivalTick) {
            if ((arrivalTick - level.getGameTime()) % 4 == 0) dust(level, owner);
            return false;
        }
        Vec3 playerSpot = landing(level, owner, null);
        Vec3 mouseSpot = playerSpot == null
                ? null
                : landing(level, scout, owner.getDimensions(owner.getPose()).makeBoundingBox(playerSpot));
        if (mouseSpot != null) {
            owner.teleportTo(
                    level, playerSpot.x, playerSpot.y, playerSpot.z, Set.of(), owner.getYRot(), owner.getXRot());
            scout.teleportTo(mouseSpot.x, mouseSpot.y, mouseSpot.z);
            owner.setDeltaMovement(Vec3.ZERO);
            scout.setDeltaMovement(Vec3.ZERO);
            owner.resetFallDistance();
            scout.resetFallDistance();
            scout.getNavigation().stop();
            scout.setAbilityCooldown(CompanionAbilities.HOMEWARD_BEAT.id(), 1200);
        } else {
            owner.sendSystemMessage(Component.translatable("message.kindredspirits.camp_blocked"));
        }
        owner.setData(KindredAttachments.BURROW_PHASE_END, -(level.getGameTime() + PHASE_TICKS));
        scout.playCompanionAnim(CompanionAnimations.EMERGE);
        dust(level, owner);
        dust(level, scout);
        return true;
    }

    private @Nullable Vec3 landing(ServerLevel level, Entity entity, @Nullable AABB reserved) {
        for (BlockPos pos : BlockPos.withinManhattan(camp.pos(), 2, 2, 2)) {
            if (level.isOutsideBuildHeight(pos)
                    || level.isOutsideBuildHeight(pos.above())
                    || !level.getWorldBorder().isWithinBounds(pos)) continue;
            Vec3 spot = DismountHelper.findSafeDismountLocation(entity.getType(), level, pos, true);
            if (spot == null) continue;
            var box = entity.getDimensions(entity.getPose()).makeBoundingBox(spot);
            if (reserved != null && reserved.intersects(box)) continue;
            if (level.noCollision(entity, box) && !level.containsAnyLiquid(box)) return spot;
        }
        return null;
    }

    private static void dust(ServerLevel level, Entity entity) {
        var ground = level.getBlockState(entity.blockPosition().below());
        var particle =
                new BlockParticleOption(ParticleTypes.BLOCK, ground.isAir() ? Blocks.SAND.defaultBlockState() : ground);
        level.sendParticles(particle, entity.getX(), entity.getY() + 0.35, entity.getZ(), 22, 0.4, 0.45, 0.4, 0.07);
    }
}

package com.breakinblocks.kindredspirits.companion.ability;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.companion.CompanionAnimations;
import com.breakinblocks.kindredspirits.companion.CompanionEntity;
import com.breakinblocks.kindredspirits.item.DewcatcherWrap;
import com.breakinblocks.kindredspirits.registry.KindredAttachments;
import com.breakinblocks.kindredspirits.registry.KindredItems;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

final class DesertScout implements CompanionAbility {
    private static final Identifier HOME = KindredSpirits.id("homeward_beat");

    @Override
    public Identifier id() {
        return HOME;
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public int intervalTicks() {
        return 10;
    }

    @Override
    public boolean activate(CompanionEntity scout, ServerPlayer owner) {
        return scout.beginCampBurrow(owner);
    }

    @Override
    public void serverTick(CompanionEntity scout, @Nullable ServerPlayer owner) {}

    static void gift(CompanionEntity scout, @Nullable ServerPlayer owner) {
        if (owner == null
                || !scout.isStaying()
                || !scout.ownerWithin(owner, 12 * 12)
                || !(scout.level() instanceof ServerLevel level)) return;
        long day = Math.floorDiv(level.getServer().overworld().getDefaultClockTime(), 24000L);
        if (owner.getData(KindredAttachments.LAST_SCOUT_GIFT_DAY) >= day) return;
        owner.setData(KindredAttachments.LAST_SCOUT_GIFT_DAY, day);
        if (!scout.getRandom().nextBoolean()) return;

        var tables = List.of(
                BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY,
                BuiltInLootTables.DESERT_WELL_ARCHAEOLOGY,
                BuiltInLootTables.OCEAN_RUIN_COLD_ARCHAEOLOGY,
                BuiltInLootTables.OCEAN_RUIN_WARM_ARCHAEOLOGY,
                BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_COMMON,
                BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_RARE);
        var table = level.getServer()
                .reloadableRegistries()
                .getLootTable(tables.get(scout.getRandom().nextInt(tables.size())));
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, scout.position())
                .withParameter(LootContextParams.THIS_ENTITY, owner)
                .withParameter(LootContextParams.TOOL, new ItemStack(Items.BRUSH))
                .withLuck(owner.getLuck())
                .create(LootContextParamSets.ARCHAEOLOGY);
        var loot = table.getRandomItems(params);
        if (loot.isEmpty()) return;
        var gift = loot.get(scout.getRandom().nextInt(loot.size()));
        scout.getLookControl().setLookAt(owner, 90, 30);
        scout.playCompanionAnim(CompanionAnimations.DIG);
        owner.sendSystemMessage(Component.translatable(
                "message.kindredspirits.scout_gift", scout.getDisplayName(), gift.getHoverName()));
        owner.getInventory().placeItemBackInInventory(gift, Prediction.SERVER_ONLY);
    }

    static void listen(CompanionEntity scout, @Nullable ServerPlayer owner) {
        if (owner == null
                || !scout.ownerWithin(owner, 144)
                || CompanionEntity.withAbility(owner, 12, CompanionAbilities.SAND_LISTENER)
                                .orElse(null)
                        != scout) return;
        scout
                .level()
                .getEntitiesOfClass(
                        LivingEntity.class,
                        scout.getBoundingBox().inflate(12),
                        mob -> mob.isAlive()
                                && CompanionEntity.isHostile(mob)
                                && scout.distanceToSqr(mob) <= 144
                                && scout.hasLineOfSight(mob))
                .stream()
                .min(Comparator.comparingDouble(mob -> scout.distanceToSqr(mob)))
                .ifPresent(mob -> {
                    scout.getLookControl().setLookAt(mob, 90, 30);
                    trail(owner, scout.position(), mob.position(), ParticleTypes.WAX_ON);
                });
    }

    static void veil(CompanionEntity scout) {
        var ability = CompanionAbilities.DUST_VEIL.id();
        if (!scout.isAbilityReady(ability)) return;
        boolean charged =
                scout.hasEquipment(KindredItems.DEWCATCHER_WRAP.get()) && DewcatcherWrap.charges(scout.equipment()) > 0;
        int radius = charged ? 6 : 4;
        for (var mob : scout.level()
                .getEntitiesOfClass(
                        LivingEntity.class,
                        scout.getBoundingBox().inflate(radius),
                        mob -> CompanionEntity.isHostile(mob) && scout.distanceToSqr(mob) <= radius * radius)) {
            mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, charged ? 120 : 80, 0));
        }
        if (charged) DewcatcherWrap.addCharge(scout.equipment(), -1);
        scout.playCompanionAnim(charged ? CompanionAnimations.SHOOT : CompanionAnimations.SPECIAL_ATTACK);
        scout.burst(ParticleTypes.POOF, 8);
        scout.setAbilityCooldown(ability, 900);
    }

    static void findWater(CompanionEntity scout, @Nullable ServerPlayer owner) {
        if (owner == null
                || !scout.ownerWithin(owner, 144)
                || !(scout.level() instanceof ServerLevel level)
                || !level.getBlockState(scout.blockPosition().below()).is(BlockTags.SAND)
                || CompanionEntity.withAbility(owner, 12, CompanionAbilities.WATER_FINDER)
                                .orElse(null)
                        != scout) return;
        BlockPos origin = scout.blockPosition();
        BlockPos best = null;
        double nearest = Double.POSITIVE_INFINITY;
        for (int x = -24; x <= 24; x++) {
            for (int z = -24; z <= 24; z++) {
                int horizontal = x * x + z * z;
                if (horizontal > 576 || horizontal >= nearest) continue;
                BlockPos column = origin.offset(x, 0, z);
                if (!level.hasChunkAt(column)) continue;
                BlockPos surface = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, column)
                        .below();
                double distance = surface.distSqr(origin);
                if (Math.abs(surface.getY() - origin.getY()) <= 8
                        && distance < nearest
                        && level.getFluidState(surface).is(FluidTags.WATER)
                        && level.getFluidState(surface).isSource()) {
                    best = surface;
                    nearest = distance;
                }
            }
        }
        if (best == null) return;
        Vec3 target = Vec3.atCenterOf(best);
        scout.getLookControl().setLookAt(target.x, target.y, target.z);
        scout.playCompanionAnim(CompanionAnimations.DIG);
        trail(owner, scout.position(), target, ParticleTypes.SPLASH);
        if (scout.hasEquipment(KindredItems.DEWCATCHER_WRAP.get())) {
            DewcatcherWrap.addCharge(scout.equipment(), 1);
        }
    }

    private static void trail(ServerPlayer owner, Vec3 origin, Vec3 target, ParticleOptions particle) {
        Vec3 direction = target.subtract(origin).horizontal().normalize();
        for (int step = 1; step <= 3; step++) {
            Vec3 point = origin.add(direction.scale(step * 0.75));
            owner.level().sendParticles(owner, particle, true, false, point.x, origin.y + 0.45, point.z, 1, 0, 0, 0, 0);
        }
    }
}

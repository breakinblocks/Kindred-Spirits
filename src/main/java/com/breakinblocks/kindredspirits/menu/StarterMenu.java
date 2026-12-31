package com.breakinblocks.kindredspirits.menu;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.companion.CompanionSpawns;
import com.breakinblocks.kindredspirits.companion.CompanionSpecies;
import com.breakinblocks.kindredspirits.companion.CompanionWorldData;
import com.breakinblocks.kindredspirits.config.KindredConfig;
import com.breakinblocks.kindredspirits.item.KindredCharmItem;
import com.breakinblocks.kindredspirits.registry.KindredAttachments;
import com.breakinblocks.kindredspirits.registry.KindredEntities;
import com.breakinblocks.kindredspirits.registry.KindredItems;
import com.breakinblocks.kindredspirits.registry.KindredMenus;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

@EventBusSubscriber(modid = KindredSpirits.MOD_ID)
public final class StarterMenu extends AbstractContainerMenu {
    public static final DataMapType<EntityType<?>, Boolean> STARTERS = DataMapType.builder(
                    KindredSpirits.id("starter"), Registries.ENTITY_TYPE, Codec.BOOL)
            .build();

    private final InteractionHand hand;
    private final ItemStack charm;

    public record BaseStats(double health, double attack, double armour, double speed) {
        static BaseStats of(CompanionSpecies species) {
            return new BaseStats(species.baseHealth(), species.attackDamage(), species.armour(), species.moveSpeed());
        }

        void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeDouble(health);
            buffer.writeDouble(attack);
            buffer.writeDouble(armour);
            buffer.writeDouble(speed);
        }

        static BaseStats read(RegistryFriendlyByteBuf buffer) {
            return new BaseStats(buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        }
    }

    private final List<CompanionSpecies> choices;
    private final Map<CompanionSpecies, BaseStats> stats;

    private StarterMenu(int id, InteractionHand hand, ItemStack charm, EnumMap<CompanionSpecies, BaseStats> stats) {
        super(KindredMenus.STARTER.get(), id);
        this.hand = hand;
        this.charm = charm;
        this.choices = List.copyOf(stats.keySet());
        this.stats = Map.copyOf(stats);
    }

    @SubscribeEvent
    public static void registerDataMap(RegisterDataMapTypesEvent event) {
        event.register(STARTERS);
    }

    @SubscribeEvent
    public static void firstJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.getData(KindredAttachments.STARTER_CHECKED))
            return;
        player.setData(KindredAttachments.STARTER_CHECKED, true);
        if (!KindredConfig.COMMON.startWithKindred.get()
                || player.level()
                        .getServer()
                        .getPlayerList()
                        .loadPlayerData(player.nameAndId())
                        .isPresent()) return;
        var stack = KindredItems.KINDRED_CHARM.toStack();
        stack.set(KindredItems.STARTER_CHARM.get(), Unit.INSTANCE);
        player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
    }

    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.containerMenu instanceof StarterMenu
                && event.getOriginalDamage() > 0) player.closeContainer();
    }

    private static boolean eligible(CompanionSpecies species) {
        return Boolean.TRUE.equals(KindredEntities.holder(species).getData(STARTERS));
    }

    public static void open(ServerPlayer player, InteractionHand hand) {
        CompanionWorldData.reconcile(player);
        if (KindredAttachments.bond(player).isBound()) {
            player.sendSystemMessage(Component.translatable("screen.kindredspirits.starter.bonded"));
            return;
        }
        var choices = Arrays.stream(CompanionSpecies.values())
                .filter(StarterMenu::eligible)
                .toList();
        if (choices.isEmpty()) {
            player.sendSystemMessage(Component.translatable("screen.kindredspirits.starter.empty"));
            return;
        }
        var stats = new EnumMap<CompanionSpecies, BaseStats>(CompanionSpecies.class);
        for (var species : choices) stats.put(species, BaseStats.of(species));
        var charm = player.getItemInHand(hand);
        player.openMenu(
                new SimpleMenuProvider(
                        (id, inventory, viewer) -> new StarterMenu(id, hand, charm, stats),
                        Component.translatable("screen.kindredspirits.starter.title")) {
                    @Override
                    public void writeClientSideData(
                            ServerPlayer viewer, AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
                        buffer.writeEnum(hand);
                        buffer.writeEnumSet(EnumSet.copyOf(choices), CompanionSpecies.class);
                        stats.values().forEach(values -> values.write(buffer));
                    }
                });
    }

    public static StarterMenu client(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        var hand = data.readEnum(InteractionHand.class);
        var stats = new EnumMap<CompanionSpecies, BaseStats>(CompanionSpecies.class);
        for (var species : data.readEnumSet(CompanionSpecies.class)) stats.put(species, BaseStats.read(data));
        return new StarterMenu(id, hand, inventory.player.getItemInHand(hand), stats);
    }

    public BaseStats stats(CompanionSpecies species) {
        return stats.get(species);
    }

    public List<CompanionSpecies> choices() {
        return choices;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive()
                && !player.isSpectator()
                && player.getItemInHand(hand) == charm
                && charm.is(KindredItems.KINDRED_CHARM)
                && charm.has(KindredItems.STARTER_CHARM.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player viewer, int index) {
        if (!(viewer instanceof ServerPlayer player)
                || player.containerMenu != this
                || !stillValid(player)
                || index < 0
                || index >= choices.size()) return false;
        CompanionWorldData.reconcile(player);
        var species = choices.get(index);
        if (!eligible(species) || KindredAttachments.bond(player).isBound()) {
            player.closeContainer();
            return false;
        }
        var level = player.level();
        var type = KindredEntities.type(species);
        for (BlockPos pos : BlockPos.withinManhattan(player.blockPosition(), 3)) {
            var spot = DismountHelper.findSafeDismountLocation(type, level, pos, true);
            if (spot == null) continue;
            var box = type.getDimensions().makeBoundingBox(spot);
            if (box.intersects(player.getBoundingBox())
                    || !level.getWorldBorder().isWithinBounds(box)
                    || !level.noCollision(box)
                    || level.containsAnyLiquid(box)) continue;
            var companion = CompanionSpawns.spawnWild(level, species, spot, player.getYRot());
            if (companion == null) break;
            companion.adopt(player);
            KindredCharmItem.bind(player, companion);
            charm.remove(KindredItems.STARTER_CHARM.get());
            player.closeContainer();
            return true;
        }
        player.sendSystemMessage(Component.translatable("screen.kindredspirits.starter.no_room"));
        player.closeContainer();
        return false;
    }
}

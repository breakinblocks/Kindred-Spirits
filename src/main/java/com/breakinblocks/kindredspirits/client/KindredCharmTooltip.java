package com.breakinblocks.kindredspirits.client;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.companion.CompanionSnapshot;
import com.breakinblocks.kindredspirits.companion.CompanionSpecies;
import com.breakinblocks.kindredspirits.item.KindredCharmItem;
import com.breakinblocks.kindredspirits.net.CharmView;
import com.breakinblocks.kindredspirits.registry.KindredAttachments;
import com.breakinblocks.kindredspirits.registry.KindredAttachments.CompanionBond;
import com.breakinblocks.kindredspirits.registry.KindredItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = KindredSpirits.MOD_ID, value = Dist.CLIENT)
public final class KindredCharmTooltip {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof KindredCharmItem) || event.getEntity() == null) {
            return;
        }

        if (event.getItemStack().has(KindredItems.STARTER_CHARM.get())) {
            event.getToolTip()
                    .add(Component.translatable("tooltip.kindredspirits.starter_charm")
                            .withStyle(ChatFormatting.GOLD));
            return;
        }
        CompanionBond bond = KindredAttachments.bond(event.getEntity());

        if (!bond.isBound()) {
            event.getToolTip()
                    .add(Component.translatable("tooltip.kindredspirits.charm_unbound")
                            .withStyle(ChatFormatting.GRAY));
            return;
        }

        CompanionSnapshot snapshot = bond.snapshot().orElseThrow();
        var progress = event.getEntity().getData(KindredAttachments.TOOLTIP_PROGRESS);
        if (progress.bondMaxLevel() == 0) return;

        event.getToolTip()
                .add(Component.translatable("tooltip.kindredspirits.charm_species", snapshot.displayName())
                        .withStyle(ChatFormatting.GOLD));
        event.getToolTip()
                .add(Component.translatable(
                                "tooltip.kindredspirits.charm_level", snapshot.level(), progress.experienceToNext())
                        .withStyle(ChatFormatting.GRAY));
        if (snapshot.stars() > 0) {
            event.getToolTip()
                    .add(Component.translatable(
                                    "tooltip.kindredspirits.charm_stars", CharmView.starText(snapshot.stars()))
                            .withStyle(ChatFormatting.YELLOW));
        }
        event.getToolTip()
                .add(Component.translatable(
                                "tooltip.kindredspirits.charm_bond", progress.bondLevel(), progress.bondMaxLevel())
                        .withStyle(ChatFormatting.GRAY));

        snapshot.resolveSpecies().ifPresent(species -> {
            for (CompanionSpecies.Unlock unlock : species.unlocks()) {
                boolean unlocked = unlock.isMet(snapshot.level(), progress.bondLevel());
                event.getToolTip()
                        .add(Component.literal("  ")
                                .append(unlock.label(
                                        unlock.ability().displayName(), snapshot.level(), progress.bondLevel()))
                                .withStyle(unlocked ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
            }
        });

        int reviveSeconds = bond.reviveSecondsLeft(event.getEntity().level().getGameTime());
        if (reviveSeconds > 0) {
            event.getToolTip()
                    .add(Component.translatable("tooltip.kindredspirits.charm_recovering", reviveSeconds)
                            .withStyle(ChatFormatting.RED));
        } else {
            event.getToolTip()
                    .add(Component.translatable(
                                    bond.stored()
                                            ? "tooltip.kindredspirits.charm_resting"
                                            : "tooltip.kindredspirits.charm_out")
                            .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private KindredCharmTooltip() {}
}

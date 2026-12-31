package com.breakinblocks.kindredspirits.item;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;

public final class DewcatcherWrap extends KindredEquipmentItem {
    private static final String CHARGES = "kindredspirits:dew";
    public static final int CAPACITY = 10;

    public DewcatcherWrap(Properties properties) {
        super(properties, List.of());
    }

    public static int charges(ItemStack stack) {
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        int legacy = stack.getOrDefault(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false) ? 1 : 0;
        return data.contains(CHARGES) ? Math.clamp(data.copyTag().getIntOr(CHARGES, legacy), 0, CAPACITY) : legacy;
    }

    public static void addCharge(ItemStack stack, int change) {
        int old = charges(stack);
        int count = Math.clamp((long) old + change, 0, CAPACITY);
        if (old == count) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(CHARGES, count));
        if (count > 0) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        else stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        lines.accept(Component.translatable("item.kindredspirits.dewcatcher_wrap.charges", charges(stack), CAPACITY));
    }
}

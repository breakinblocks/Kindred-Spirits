package com.breakinblocks.kindredspirits.client.render;

import com.breakinblocks.kindredspirits.companion.CompanionEntity;
import com.breakinblocks.kindredspirits.registry.KindredItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

final class DewcatcherLayer extends BlockAndItemGeoLayer<CompanionEntity> {
    DewcatcherLayer(CompanionRenderer renderer) {
        super(renderer);
    }

    @Override
    protected ItemStack getStackForBone(GeoBone bone, CompanionEntity mouse) {
        if (!bone.getName().equals("body") || !mouse.hasEquipment(KindredItems.DEWCATCHER_WRAP.get())) return null;
        return mouse.flaskFull()
                ? PotionContents.createItemStack(Items.POTION, Potions.WATER)
                : new ItemStack(Items.GLASS_BOTTLE);
    }

    @Override
    protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, CompanionEntity mouse) {
        return ItemDisplayContext.FIXED;
    }

    @Override
    protected void renderStackForBone(
            PoseStack pose,
            GeoBone bone,
            ItemStack stack,
            CompanionEntity mouse,
            MultiBufferSource buffers,
            float tick,
            int light,
            int overlay) {
        pose.pushPose();
        pose.translate(0, 0.14, 0.17);
        pose.mulPose(Axis.XP.rotationDegrees(-22));
        pose.scale(0.23f, 0.23f, 0.23f);
        super.renderStackForBone(pose, bone, stack, mouse, buffers, tick, light, overlay);
        pose.popPose();
    }
}

package com.breakinblocks.kindredspirits.client.render;

import com.breakinblocks.kindredspirits.companion.CompanionEntity;
import com.breakinblocks.kindredspirits.registry.KindredItems;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.renderer.layer.builtin.BlockAndItemGeoLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

final class DewcatcherLayer extends BlockAndItemGeoLayer<CompanionEntity, Void, LivingEntityRenderState> {
    DewcatcherLayer(EntityRendererProvider.Context context, CompanionRenderer renderer) {
        super(context, renderer);
    }

    @Override
    protected List<RenderData> getRelevantBones(
            CompanionEntity mouse, Void unused, LivingEntityRenderState state, float tick) {
        if (!mouse.hasEquipment(KindredItems.DEWCATCHER_WRAP.get())) return List.of();
        ItemStack flask = mouse.flaskFull()
                ? PotionContents.createItemStack(Items.POTION, Potions.WATER)
                : new ItemStack(Items.GLASS_BOTTLE);
        ItemStackRenderState item = new ItemStackRenderState();
        this.itemModelResolver.updateForLiving(item, flask, ItemDisplayContext.FIXED, mouse);
        return List.of(RenderData.item("body", ItemDisplayContext.FIXED, item));
    }

    @Override
    public void addRenderData(CompanionEntity mouse, Void unused, LivingEntityRenderState state, float tick) {
        state.addGeckolibData(CONTENTS, this.getRelevantBones(mouse, unused, state, tick));
    }

    @Override
    protected void submitItemStackRender(
            PoseStack pose,
            GeoBone bone,
            ItemStackRenderState item,
            ItemDisplayContext context,
            LivingEntityRenderState state,
            SubmitNodeCollector collector,
            int light) {
        pose.pushPose();
        pose.translate(0, 0.14f, 0.17f);
        pose.mulPose(Axis.XP.rotationDegrees(-22));
        pose.scale(0.23f, 0.23f, 0.23f);
        super.submitItemStackRender(pose, bone, item, context, state, collector, light);
        pose.popPose();
    }
}

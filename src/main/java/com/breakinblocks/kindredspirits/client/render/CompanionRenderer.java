package com.breakinblocks.kindredspirits.client.render;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.companion.CompanionAnimations;
import com.breakinblocks.kindredspirits.companion.CompanionEntity;
import com.breakinblocks.kindredspirits.companion.CompanionSpecies;
import com.breakinblocks.kindredspirits.config.KindredConfig;
import com.breakinblocks.kindredspirits.net.CharmView;
import com.breakinblocks.kindredspirits.registry.KindredItems;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.registries.DeferredItem;

public class CompanionRenderer extends GeoEntityRenderer<CompanionEntity, LivingEntityRenderState> {
    static final DataTicket<String> EQUIPMENT = DataTicket.create("kindredspirits:equipment", String.class);
    static final DataTicket<Integer> DYE = DataTicket.create("kindredspirits:dye", Integer.class);
    static final DataTicket<String> SKIN = DataTicket.create("kindredspirits:skin", String.class);

    private final CompanionSpecies species;

    public CompanionRenderer(EntityRendererProvider.Context context, CompanionSpecies species) {
        this(context, species, modelFor(species));
        this.withRenderLayer(new DyeMaskGeoLayer(this));
        if (species == CompanionSpecies.MUADDIB) this.withRenderLayer(new DewcatcherLayer(context, this));
        if (species.hasGlowMask())
            this.withRenderLayer(new AutoGlowingGeoLayer<>(this) {
                @Override
                protected boolean shouldAddZOffset(LivingEntityRenderState renderState) {
                    return true;
                }
            });
    }

    private static GeoModel<CompanionEntity> modelFor(CompanionSpecies species) {
        return switch (species) {
            case QUOKKA -> new EquippedVariantGeoModel(species, KindredItems.QUOKKA_SNACK, "quokka_snack");
            case GREMLIN -> new EquippedVariantGeoModel(species, KindredItems.BATTERY, "gremlin_battery");
            case NIGHTFOX -> new EquippedVariantGeoModel(species, KindredItems.RUNNING_SHOES, "nightfox_boots");
            case TREX -> new EquippedVariantGeoModel(species, KindredItems.BOXING_GLOVES, "trex_gloves");
            case BABY_DRAGON -> new EquippedVariantGeoModel(species, KindredItems.DRAGON_TABLET, "baby_dragon_tablet");
            default -> new CompanionGeoModel(KindredSpirits.id(species.getSerializedName()));
        };
    }

    static boolean wears(GeoRenderState state, DeferredItem<?> item) {
        return item.getId().toString().equals(state.getOrDefaultGeckolibData(EQUIPMENT, ""));
    }

    protected CompanionRenderer(
            EntityRendererProvider.Context context, CompanionSpecies species, GeoModel<CompanionEntity> model) {
        super(context, model);
        this.species = species;
        this.withScale(species.renderScale());
        this.shadowRadius = species.width() * 0.6f;
    }

    @Override
    public void addRenderData(
            CompanionEntity entity, Void relatedObject, LivingEntityRenderState renderState, float partialTick) {
        super.addRenderData(entity, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(EQUIPMENT, entity.equipmentId());
        renderState.addGeckolibData(DYE, entity.getDyeId());
        renderState.addGeckolibData(SKIN, this.species.usesPlayerSkin() ? "" : entity.getSkinName());
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<LivingEntityRenderState> renderPass, float width, float height) {
        float ageScale = renderPass.renderState().ageScale;
        super.scaleModelForRender(renderPass, width * ageScale, height * ageScale);
    }

    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return this.species.hasAnimation(CompanionAnimations.DEATH) ? 0.0f : super.getDeathMaxRotation(renderState);
    }

    @Override
    public void adjustModelBonesForRender(
            RenderPassInfo<LivingEntityRenderState> renderPass, BoneSnapshots boneSnapshots) {
        super.adjustModelBonesForRender(renderPass, boneSnapshots);

        List<String> headBones = this.species.headBones();
        if (headBones.isEmpty()) {
            return;
        }

        LivingEntityRenderState state = renderPass.renderState();
        float limit = this.species.maxHeadYaw();
        float yaw = Math.clamp(state.yRot, -limit, limit) * Mth.DEG_TO_RAD / headBones.size();
        float pitch = Math.clamp(state.xRot, -limit, limit) * Mth.DEG_TO_RAD / headBones.size();

        boolean yawOnZ = this.species.headYawAxis() == Direction.Axis.Z;

        for (String bone : headBones) {
            boneSnapshots.ifPresent(bone, snapshot -> {
                snapshot.setRotX(snapshot.getRotX() + pitch);
                if (yawOnZ) {
                    snapshot.setRotZ(snapshot.getRotZ() + yaw);
                } else {
                    snapshot.setRotY(snapshot.getRotY() + yaw);
                }
            });
        }
    }

    @Override
    public void extractRenderState(CompanionEntity entity, LivingEntityRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);

        if (entity.isTame() && KindredConfig.CLIENT.showLevelInName.get()) {
            int stars = entity.getStars();
            state.nameTag = stars > 0
                    ? Component.translatable(
                                    "entity.kindredspirits.name_with_stars",
                                    entity.getDisplayName(),
                                    entity.getLevel(),
                                    CharmView.starText(stars))
                            .withStyle(
                                    stars >= entity.configuredMaxStars() ? ChatFormatting.GOLD : ChatFormatting.WHITE)
                    : Component.translatable(
                            "entity.kindredspirits.name_with_level", entity.getDisplayName(), entity.getLevel());
        }
    }
}

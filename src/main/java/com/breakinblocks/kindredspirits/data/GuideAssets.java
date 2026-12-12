package com.breakinblocks.kindredspirits.data;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.item.KindredGuideItem;
import com.breakinblocks.kindredspirits.registry.KindredItems;
import guideme.GuideItemSettings;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = KindredSpirits.MOD_ID, value = Dist.CLIENT)
public record GuideAssets(PackOutput output) implements DataProvider {
    @SubscribeEvent
    public static void gatherAssets(GatherDataEvent.Client event) {
        if (KindredItems.GUIDE.isPresent()) {
            event.createProvider(GuideAssets::new);
        }
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        var settings = new GuideItemSettings(
                Optional.of(Component.translatable(KindredGuideItem.TITLE_KEY)), List.of(), Optional.empty());
        var model = new ClientItem(
                ItemModelUtils.plainModel(Identifier.withDefaultNamespace("item/knowledge_book")),
                ClientItem.Properties.DEFAULT);
        return CompletableFuture.allOf(
                DataProvider.saveStable(
                        cache,
                        GuideItemSettings.CODEC.fieldOf("item_settings").codec(),
                        settings,
                        output.createPathProvider(Target.RESOURCE_PACK, "guideme_guides")
                                .json(KindredGuideItem.GUIDE_ID)),
                DataProvider.saveStable(
                        cache,
                        ClientItem.CODEC,
                        model,
                        output.createPathProvider(Target.RESOURCE_PACK, "items").json(KindredGuideItem.GUIDE_ID)));
    }

    @Override
    public String getName() {
        return "Kindred Spirits guidebook assets";
    }
}

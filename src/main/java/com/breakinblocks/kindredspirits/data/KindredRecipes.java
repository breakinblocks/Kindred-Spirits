package com.breakinblocks.kindredspirits.data;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.registry.KindredItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = KindredSpirits.MOD_ID)
public final class KindredRecipes extends RecipeProvider {
    private KindredRecipes(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements, KindredSpirits.MOD_ID);
    }

    @SubscribeEvent
    public static void gatherRecipes(GatherDataRegistryEntriesEvent event) {
        if (KindredItems.GUIDE.isPresent()) {
            event.add(RecipeProvider.asBootstrap(KindredRecipes::new));
        }
    }

    @Override
    protected void buildRecipes() {
        shapeless(RecipeCategory.MISC, KindredItems.GUIDE.orElseThrow().get())
                .requires(Items.BOOK)
                .requires(Items.CARROT)
                .requires(Items.APPLE)
                .requires(Items.POTATO)
                .unlockedBy(getHasName(Items.BOOK), has(Items.BOOK))
                .save(output.withConditions(new ModLoadedCondition("guideme")));
    }
}

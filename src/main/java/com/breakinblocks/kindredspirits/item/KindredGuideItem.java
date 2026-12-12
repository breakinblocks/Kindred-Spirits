package com.breakinblocks.kindredspirits.item;

import com.breakinblocks.kindredspirits.KindredSpirits;
import guideme.GuidesCommon;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class KindredGuideItem extends Item {
    public static final Identifier GUIDE_ID = KindredSpirits.id("guide");
    public static final String TITLE_KEY = "guide.kindredspirits.title";

    public KindredGuideItem(Properties properties) {
        super(properties.overrideDescription(TITLE_KEY));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            GuidesCommon.openGuide(player, GUIDE_ID);
        }
        return InteractionResult.SUCCESS;
    }
}

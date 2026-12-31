package com.breakinblocks.kindredspirits.client.screen;

import com.breakinblocks.kindredspirits.companion.CompanionEntity;
import com.breakinblocks.kindredspirits.companion.CompanionSpecies;
import com.breakinblocks.kindredspirits.menu.StarterMenu;
import com.breakinblocks.kindredspirits.registry.KindredEntities;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class StarterScreen extends AbstractContainerScreen<StarterMenu> {
    private long selectionTime;
    private final Map<CompanionSpecies, CompanionEntity> previews = new EnumMap<>(CompanionSpecies.class);
    private final DecimalFormat statFormat = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private int selected;
    private int left, top, right, bottom, stageLeft, detailLeft;
    private Button confirm;
    private StarterRoster roster;

    public StarterScreen(StarterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 0, 0);
        selectionTime = Util.getMillis();
    }

    @Override
    protected void init() {
        super.init();
        int w = Math.min(640, width - 12);
        int h = Math.min(256, height - 12);
        left = (width - w) / 2;
        top = (height - h) / 2;
        right = left + w;
        bottom = top + h;
        boolean compact = w < 360;
        int columns = compact ? 1 : 2;
        int rosterWidth = compact ? 73 : Math.clamp(w / 4, 120, 150);
        stageLeft = left + rosterWidth + 14;
        detailLeft = right - Math.clamp(w / 3, 100, 184);
        int rowHeight = compact ? 23 : 55;
        int tileWidth = rosterWidth / columns;
        int rosterTop = top + 28;
        int rosterHeight = bottom - 8 - rosterTop;
        int rows = Math.ceilDiv(menu.choices().size(), columns);
        int trackWidth = rows * rowHeight + 4 > rosterHeight ? 7 : 0;
        stageLeft += trackWidth;
        var tiles = new ArrayList<Button>();
        for (int i = 0; i < menu.choices().size(); i++) {
            tiles.add(portraitButton(i, tileWidth - 5, rowHeight - 5));
        }
        double scroll = roster == null ? 0 : roster.scrollAmount();
        roster = addRenderableWidget(new StarterRoster(
                minecraft,
                left + 8,
                rosterTop,
                rosterWidth + trackWidth,
                rosterHeight,
                rowHeight,
                columns,
                tileWidth,
                tiles));
        roster.setScrollAmount(scroll);
        confirm = addRenderableWidget(KindredSurface.button(
                detailLeft + 5,
                bottom - 27,
                right - detailLeft - 10,
                20,
                confirmLabel(),
                b -> {
                    if (minecraft.gameMode != null)
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, selected);
                },
                true));
    }

    private Button portraitButton(int index, int width, int height) {
        var species = menu.choices().get(index);
        return new Button(0, 0, width, height, name(species), button -> select(index), narration -> narration.get()) {
            private final KindredSurface.Hover hover = new KindredSurface.Hover();

            @Override
            protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
                int x = getX(), y = getY();
                float heat = hover.amount(isHovered() || isFocused());
                int edge = selected == index
                        ? KindredSurface.ACCENT
                        : ARGB.srgbLerp(heat, KindredSurface.LINE, KindredSurface.HIGHLIGHT);
                int fill = ARGB.srgbLerp(
                        selected == index ? 0.19f : heat * 0.12f, KindredSurface.CARD, KindredSurface.ACCENT);
                KindredSurface.panel(g, x, y, x + width, y + height, edge, fill, KindredSurface.RADIUS, false);
                if (selected == index)
                    g.fill(x + width / 2 - 7, y + 1, x + width / 2 + 7, y + 3, KindredSurface.ACCENT);
                boolean portrait = height >= 29;
                if (portrait) model(g, species, x + 3, y + 3, x + width - 3, y + height - 13);
                g.centeredText(
                        font,
                        getMessage(),
                        x + width / 2,
                        portrait ? y + height - 11 : y + (height - 8) / 2,
                        selected == index ? KindredSurface.ACCENT : KindredSurface.TEXT);
            }
        };
    }

    private static Component name(CompanionSpecies species) {
        return KindredEntities.type(species).getDescription();
    }

    private void select(int index) {
        if (selected != index) selectionTime = Util.getMillis();
        selected = index;
        confirm.setMessage(confirmLabel());
    }

    private Component confirmLabel() {
        return Component.translatable(
                "screen.kindredspirits.starter.select", name(menu.choices().get(selected)));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        KindredSurface.panel(
                g, left, top, right, bottom, KindredSurface.LINE, KindredSurface.INK, KindredSurface.RADIUS + 3, true);
        g.centeredText(font, title, (left + right) / 2, top + 9, KindredSurface.TEXT);
        int tw = font.width(title) / 2 + 10, center = (left + right) / 2;
        g.fill(left + 14, top + 13, center - tw, top + 14, KindredSurface.LINE);
        g.fill(center + tw, top + 13, right - 14, top + 14, KindredSurface.LINE);
        var species = menu.choices().get(selected);
        int stageTop = top + 30, end = detailLeft - 6, floor = bottom - 36;
        KindredSurface.panel(
                g,
                stageLeft,
                stageTop,
                end,
                bottom - 10,
                KindredSurface.LINE,
                KindredSurface.STAGE,
                KindredSurface.RADIUS + 1,
                false);
        KindredSurface.panel(
                g,
                detailLeft,
                stageTop,
                right - 3,
                bottom - 31,
                KindredSurface.LINE,
                KindredSurface.PANEL,
                KindredSurface.RADIUS,
                false);
        int cx = (stageLeft + end) / 2, span = (end - stageLeft - 16) / 2;
        int rim = ARGB.srgbLerp(0.45f, KindredSurface.STAGE, KindredSurface.HIGHLIGHT);
        KindredSurface.panel(
                g,
                cx - span,
                floor - 3,
                cx + span,
                floor + 5,
                rim,
                ARGB.srgbLerp(0.45f, KindredSurface.STAGE, rim),
                4,
                false);
        int skyWidth = Math.max(1, end - stageLeft - 18);
        int skyHeight = Math.max(1, floor - stageTop - 16);
        for (int i = 0; i < 18; i++) {
            int sx = stageLeft + 9 + (i * 47) % skyWidth;
            int sy = stageTop + 7 + (i * 31) % skyHeight;
            g.fill(sx, sy, sx + 1, sy + 1, i % 4 == 0 ? 0xB9DCD5FF : 0x666E668A);
        }
        int inset = KindredSurface.revealInset(selectionTime);
        model(g, species, stageLeft + 3 + inset, stageTop + 36 + inset, end - 4 - inset, floor + 12 - inset);
        int x = detailLeft + 6, y = stageTop + 6, wrap = right - x - 6;
        g.text(font, name(species), x, y, KindredSurface.ACCENT);
        g.fill(x, y + 12, right - 7, y + 13, KindredSurface.LINE);
        y += 18;
        var description = Component.translatable("screen.kindredspirits.starter." + species.getSerializedName());
        g.textWithWordWrap(font, description, x, y, wrap, KindredSurface.TEXT);
        y += font.wordWrapHeight(description, wrap) + 10;
        var abilities = species.abilitiesAt(1, 0);
        if (y + 10 + abilities.size() * 11 < bottom - 90) {
            g.text(font, Component.translatable("screen.kindredspirits.starter.skills"), x, y, KindredSurface.ACCENT);
            for (var ability : abilities) {
                y += 11;
                g.text(font, ability.displayName(), x, y, KindredSurface.TEXT);
            }
        }
        drawBaseStats(g, species, detailLeft + 6, bottom - 88, right - 7);
    }

    private void drawBaseStats(GuiGraphicsExtractor g, CompanionSpecies species, int x, int y, int end) {
        var stats = menu.stats(species);
        g.fill(x, y, end, y + 1, KindredSurface.LINE);
        g.text(
                font,
                Component.translatable("screen.kindredspirits.starter.base_stats"),
                x,
                y + 4,
                KindredSurface.ACCENT);
        statRow(g, x, y + 16, end, "health", stats.health());
        statRow(g, x, y + 26, end, "attack", stats.attack());
        statRow(g, x, y + 36, end, "armour", stats.armour());
        statRow(g, x, y + 46, end, "speed", stats.speed());
    }

    private void statRow(GuiGraphicsExtractor g, int x, int y, int end, String key, double value) {
        g.text(
                font,
                Component.translatable("screen.kindredspirits.stat." + key),
                x,
                y,
                ARGB.srgbLerp(0.8f, KindredSurface.LINE, KindredSurface.TEXT));
        String number = statFormat.format(value);
        g.text(font, number, end - font.width(number), y, KindredSurface.TEXT);
    }

    private void model(GuiGraphicsExtractor g, CompanionSpecies species, int x0, int y0, int x1, int y1) {
        if (minecraft.level == null || minecraft.player == null) return;
        CompanionEntity entity = previews.computeIfAbsent(species, key -> {
            var preview = KindredEntities.type(key).create(minecraft.level, EntitySpawnReason.LOAD);
            if (preview != null) {
                preview.setId(-2000 - key.ordinal());
                preview.setOnGround(true);
                if (key.usesPlayerSkin())
                    preview.setSkinName(minecraft.getGameProfile().name());
            }
            return preview;
        });
        if (entity == null) return;
        entity.tickCount = minecraft.player.tickCount;
        var partial = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var state = minecraft.getEntityRenderDispatcher().getRenderer(entity).createRenderState(entity, partial);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 205;
            living.yRot = 0;
            living.xRot = 0;
        }
        int scale = Math.max(1, (int) Math.min(
                (x1 - x0) * 0.65 / Math.max(0.7, species.width()), (y1 - y0) * 0.7 / Math.max(0.5, species.height())));
        g.entity(
                state,
                scale,
                new Vector3f(0, state.boundingBoxHeight * 0.5f, 0),
                new Quaternionf().rotateZ((float) Math.PI),
                new Quaternionf(),
                x0,
                y0,
                x1,
                y1);
    }
}

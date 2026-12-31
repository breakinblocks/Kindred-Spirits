package com.breakinblocks.kindredspirits.client.screen;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;

final class StarterRoster extends ContainerObjectSelectionList<StarterRoster.Row> {
    private final int rowWidth;

    StarterRoster(
            Minecraft minecraft,
            int x,
            int y,
            int width,
            int height,
            int rowHeight,
            int columns,
            int tileWidth,
            List<Button> tiles) {
        super(minecraft, width, height, y, rowHeight);
        this.rowWidth = columns * tileWidth;
        setX(x);
        for (int i = 0; i < tiles.size(); i += columns) {
            addEntry(new Row(tiles.subList(i, Math.min(i + columns, tiles.size())), tileWidth));
        }
    }

    @Override
    public int getRowLeft() {
        return getX();
    }

    @Override
    public int getRowWidth() {
        return rowWidth;
    }

    @Override
    protected int getScrollbarPosition() {
        return getRight() - SCROLLBAR_WIDTH;
    }

    @Override
    protected void renderListBackground(GuiGraphics graphics) {}

    @Override
    protected void renderListSeparators(GuiGraphics graphics) {}

    static final class Row extends ContainerObjectSelectionList.Entry<Row> {
        private final List<Button> tiles;
        private final int tileWidth;

        Row(List<Button> tiles, int tileWidth) {
            this.tiles = List.copyOf(tiles);
            this.tileWidth = tileWidth;
        }

        @Override
        public List<Button> children() {
            return tiles;
        }

        @Override
        public List<Button> narratables() {
            return tiles;
        }

        @Override
        public void render(
                GuiGraphics g,
                int index,
                int y,
                int x,
                int width,
                int height,
                int mouseX,
                int mouseY,
                boolean hovered,
                float partialTick) {
            for (int i = 0; i < tiles.size(); i++) {
                Button tile = tiles.get(i);
                tile.setX(x + i * tileWidth);
                tile.setY(y);
                tile.render(g, mouseX, mouseY, partialTick);
            }
        }
    }
}

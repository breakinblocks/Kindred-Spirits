package com.breakinblocks.kindredspirits.client.screen;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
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
    protected int scrollBarX() {
        return getRight() - scrollbarWidth();
    }

    @Override
    protected void extractListBackground(GuiGraphicsExtractor graphics) {}

    @Override
    protected void extractListSeparators(GuiGraphicsExtractor graphics) {}

    static final class Row extends ContainerObjectSelectionList.Entry<Row> {
        private final List<Button> tiles;
        private final int tileWidth;

        Row(List<Button> tiles, int tileWidth) {
            this.tiles = List.copyOf(tiles);
            this.tileWidth = tileWidth;
        }

        @Override
        public void setX(int x) {
            super.setX(x);
            for (int i = 0; i < tiles.size(); i++) tiles.get(i).setX(x + i * tileWidth);
        }

        @Override
        public void setY(int y) {
            super.setY(y);
            for (Button tile : tiles) tile.setY(y);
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
        public void extractContent(
                GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
            for (Button tile : tiles) tile.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }
    }
}

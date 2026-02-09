package com.absolute.client.ui;

import com.absolute.client.module.Module;
import com.absolute.client.module.impl.render.BlockESP;
import com.absolute.client.module.impl.render.Xray;
import net.minecraft.block.Block;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BlockSelectionScreen extends Screen {
    private final Module module;
    private final Screen parent;
    private final List<Block> allBlocks;
    private List<Block> filteredBlocks;
    private String search = "";
    private int scroll = 0;

    public BlockSelectionScreen(Module module, Screen parent) {
        super(Text.of("Select Blocks for " + module.getName()));
        this.module = module;
        this.parent = parent;
        this.allBlocks = Registries.BLOCK.stream().collect(Collectors.toList());
        this.filteredBlocks = new ArrayList<>(allBlocks);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, this.width, this.height, 0x88000000, 0xAA000000);
        
        context.drawCenteredTextWithShadow(textRenderer, getTitle(), this.width / 2, 10, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Search: " + search + "_", this.width / 2, 25, 0xFFAAAAAA);

        int y = 40;
        for (int i = scroll; i < Math.min(scroll + 15, filteredBlocks.size()); i++) {
            Block block = filteredBlocks.get(i);
            String name = Registries.BLOCK.getId(block).getPath();
            boolean selected = isSelected(block);
            
            int color = selected ? 0xFF00FF00 : 0xFFFFFFFF;
            if (mouseX >= width / 2 - 50 && mouseX <= width / 2 + 50 && mouseY >= y && mouseY <= y + 10) {
                color = 0xFFFFFFAA;
            }
            
            context.drawCenteredTextWithShadow(textRenderer, name, this.width / 2, y, color);
            y += 12;
        }
        
        super.render(context, mouseX, mouseY, delta);
    }

    private boolean isSelected(Block block) {
        String id = Registries.BLOCK.getId(block).toString();
        if (module instanceof Xray) return Xray.isVisible(id);
        if (module instanceof BlockESP) return ((BlockESP) module).containsBlock(block);
        return false;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        search += chr;
        updateFilter();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 259 && !search.isEmpty()) { // Backspace
            search = search.substring(0, search.length() - 1);
            updateFilter();
            return true;
        }
        if (keyCode == 256) { // Escape
            client.setScreen(parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void updateFilter() {
        filteredBlocks = allBlocks.stream()
                .filter(b -> Registries.BLOCK.getId(b).getPath().contains(search.toLowerCase()))
                .collect(Collectors.toList());
        scroll = 0;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int y = 40;
        for (int i = scroll; i < Math.min(scroll + 15, filteredBlocks.size()); i++) {
            Block block = filteredBlocks.get(i);
            if (mouseX >= width / 2 - 50 && mouseX <= width / 2 + 50 && mouseY >= y && mouseY <= y + 10) {
                toggleBlock(block);
                return true;
            }
            y += 12;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void toggleBlock(Block block) {
        String id = Registries.BLOCK.getId(block).toString();
        if (module instanceof Xray) {
            Xray xray = (Xray) module;
            if (Xray.isVisible(id)) xray.removeBlock(id);
            else xray.addBlock(id);
        } else if (module instanceof BlockESP) {
            BlockESP besp = (BlockESP) module;
            if (besp.containsBlock(block)) besp.removeBlock(id);
            else besp.addBlock(id);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount > 0 && scroll > 0) scroll--;
        else if (verticalAmount < 0 && scroll < filteredBlocks.size() - 15) scroll++;
        return true;
    }
}


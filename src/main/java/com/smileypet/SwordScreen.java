package com.smileypet;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SwordScreen extends Screen {
    private static final int COLS = 5;
    private final Screen parent;
    private final ItemStack[] previews = new ItemStack[Swords.LIST.length];

    public SwordScreen(Screen parent) {
        super(Component.literal("Swords"));
        this.parent = parent;
        for (int i = 0; i < previews.length; i++) {
            if (i == 0) {
                previews[i] = new ItemStack(Items.NETHERITE_SWORD);
            } else {
                previews[i] = new ItemStack(Items.STICK);
                previews[i].set(DataComponents.ITEM_MODEL,
                        Identifier.fromNamespaceAndPath("smileypet", "sword_" + Swords.LIST[i][0]));
            }
        }
    }

    private int left() {
        return width / 2 - 175;
    }

    private int top() {
        return height / 2 - 112;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(width / 2 - 40, top() + 214, 80, 20).build());
    }

    private int cellX(int i) {
        return left() + 10 + (i % COLS) * 67;
    }

    private int cellY(int i) {
        return top() + 28 + (i / COLS) * 61;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        Ui.window(g, left(), top(), 350, 240);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Ui.text(g, font, "Swords", left() + 12, top() + 10, 0xFFFFC83D);
        Ui.text(g, font, "Стиль незеритового меча", left() + 60, top() + 10, 0xFF8A90A8);
        for (int i = 0; i < previews.length; i++) {
            int x = cellX(i);
            int y = cellY(i);
            boolean chosen = i == Swords.selected();
            boolean hover = mouseX >= x && mouseX < x + 63 && mouseY >= y && mouseY < y + 57;
            g.fill(x, y, x + 63, y + 57, chosen ? 0xFF3A3F57 : hover ? 0xFF2E3348 : 0xFF1E2230);
            if (chosen) {
                g.fill(x, y, x + 63, y + 1, 0xFFFFC83D);
                g.fill(x, y + 56, x + 63, y + 57, 0xFFFFC83D);
                g.fill(x, y, x + 1, y + 57, 0xFFFFC83D);
                g.fill(x + 62, y, x + 63, y + 57, 0xFFFFC83D);
            }
            Swords.previewNormal = i == 0;
            g.pose().pushMatrix();
            g.pose().translate(x + 15, y + 6);
            g.pose().scale(2, 2);
            g.renderItem(previews[i], 0, 0);
            g.pose().popMatrix();
            Swords.previewNormal = false;
            String name = Swords.LIST[i][1];
            Ui.text(g, font, name, x + 31 - Ui.width(font, name) / 2, y + 43, chosen ? 0xFFFFFFFF : 0xFFAEB3C6);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < previews.length; i++) {
            int x = cellX(i);
            int y = cellY(i);
            if (event.x() >= x && event.x() < x + 63 && event.y() >= y && event.y() < y + 57) {
                Config.set("swords.sel", i);
                Config.save();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

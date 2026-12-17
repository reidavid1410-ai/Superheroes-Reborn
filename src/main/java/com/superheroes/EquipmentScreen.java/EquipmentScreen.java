
package com.superheroes;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

public class EquipmentScreen extends HandledScreen<EquipmentScreenHandler> {

    public EquipmentScreen(
            EquipmentScreenHandler handler,
            PlayerInventory inventory,
            Text title
    ) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 166;
    }

    @Override
    protected void drawBackground(
            DrawContext context,
            float delta,
            int mouseX,
            int mouseY
    ) {
        int x = this.x;
        int y = this.y;

        context.fill(
                x, y,
                x + backgroundWidth,
                y + backgroundHeight,
                0xFF101E30
        );

        context.fill(x, y, x + backgroundWidth, y + 3, 0xFF00BFFF);
        context.fill(x, y, x + 3, y + backgroundHeight, 0xFF00BFFF);
        context.fill(x + backgroundWidth - 3, y,
                x + backgroundWidth, y + backgroundHeight, 0xFF00BFFF);
        context.fill(x, y + backgroundHeight - 3,
                x + backgroundWidth, y + backgroundHeight, 0xFF00BFFF);
    }

    @Override
    protected void drawForeground(
            DrawContext context,
            int mouseX,
            int mouseY
    ) {
        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("SUPERHEROES REBORN"),
                88, 7, 0xFFFFFF
        );

        context.drawTextWithShadow(
                textRenderer,
                Text.literal("REACTOR ARC"),
                65, 22, 0x55DDFF
        );

        context.drawTextWithShadow(
                textRenderer,
                Text.literal("TELARAÑAS"),
                105, 22, 0xFFFF7777
        );

        context.drawTextWithShadow(
                textRenderer,
                Text.literal("INVENTARIO"),
                8, 73, 0xFFFFFF
        );
    }
}

package com.superheroes;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class EquipmentScreen extends Screen {

    public EquipmentScreen() {
        super(Text.literal("Superheroes Reborn"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Cerrar"),
                button -> this.client.setScreen(null)
        ).dimensions(centerX - 50, centerY + 65, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX,
                       int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int x = this.width / 2;
        int y = this.height / 2;

        context.fill(x - 120, y - 90, x + 120, y + 90, 0xE0101828);
        context.fill(x - 118, y - 88, x + 118, y - 86, 0xFF00BFFF);

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("SUPERHEROES REBORN"),
                x, y - 75, 0xFFFFFF
        );

        context.fill(x - 105, y - 45, x - 10, y + 45, 0xFF26364A);
        context.fill(x + 10, y - 45, x + 105, y + 45, 0xFF26364A);

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("REACTOR ARC"),
                x - 57, y - 30, 0x55DDFF
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("LANZA TELARAÑAS"),
                x + 57, y - 30, 0xFF5555
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("Ranura vacía"),
                x - 57, y + 5, 0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("Ranura vacía"),
                x + 57, y + 5, 0xFFFFFF
        );

        super.render(context, mouseX, mouseY, delta);
    }
}

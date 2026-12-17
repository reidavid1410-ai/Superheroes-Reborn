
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
        int x = this.width / 2;
        int y = this.height / 2;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("CERRAR"),
                button -> this.client.setScreen(null)
        ).dimensions(x - 50, y + 75, 100, 22).build());
    }

    @Override
    public void render(DrawContext context, int mouseX,
                       int mouseY, float delta) {

        context.fill(0, 0, width, height, 0xFF07121E);

        int x = width / 2;
        int y = height / 2;

        context.fill(x - 125, y - 100, x + 125, y + 105, 0xFF101E30);

        context.fill(x - 125, y - 100, x + 125, y - 97, 0xFF00BFFF);
        context.fill(x - 125, y - 100, x - 122, y + 105, 0xFF00BFFF);
        context.fill(x + 122, y - 100, x + 125, y + 105, 0xFF00BFFF);
        context.fill(x - 125, y + 102, x + 125, y + 105, 0xFF00BFFF);

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("SUPERHEROES REBORN"),
                x, y - 82, 0xFFFFFF
        );

        context.fill(x - 110, y - 50, x - 10, y + 55, 0xFF203A52);
        context.fill(x - 110, y - 50, x - 10, y - 47, 0xFF00CFFF);

        context.fill(x + 10, y - 50, x + 110, y + 55, 0xFF38252D);
        context.fill(x + 10, y - 50, x + 110, y - 47, 0xFFFF4444);

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("REACTOR ARC"),
                x - 60, y - 30, 0x55DDFF
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("LANZA TELARAÑAS"),
                x + 60, y - 30, 0xFFFF7777
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("Ranura vacía"),
                x - 60, y + 10, 0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("Ranura vacía"),
                x + 60, y + 10, 0xFFFFFF
        );

        super.render(context, mouseX, mouseY, delta);
    }
}

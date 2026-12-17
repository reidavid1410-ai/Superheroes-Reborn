
package com.superheroes;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class AbilityHud {

    private static final int PANEL = 0xCC101923;
    private static final int BORDER = 0xFF39758A;
    private static final int ICON_BG = 0xFF203747;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int CYAN = 0xFF55DDF5;

    private static final String[] ICONS = {
            "✦", "↑", "◎", "⌁"
    };

    private static final String[] NAMES = {
            "REPULSORES", "VUELO", "TELARAÑA", "BALANCEO"
    };

    private static final String[] KEYS = {
            "G", "ESP", "RMB", "R"
    };

    public static void initialize() {
        HudRenderCallback.EVENT.register(
                (drawContext, tickCounter) -> render(drawContext)
        );
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.options.hudHidden) {
            return;
        }

        int x = 8;
        int startY = client.getWindow().getScaledHeight() - 116;

        for (int i = 0; i < ICONS.length; i++) {
            int y = startY + i * 27;

            // Fondo de cada habilidad.
            context.fill(x, y, x + 132, y + 24, PANEL);
            context.fill(x, y, x + 2, y + 24, BORDER);

            // Cuadrado del icono.
            context.fill(
                    x + 5, y + 2,
                    x + 27, y + 22,
                    ICON_BG
            );

            context.drawCenteredTextWithShadow(
                    client.textRenderer,
                    Text.literal(ICONS[i]),
                    x + 16,
                    y + 7,
                    CYAN
            );

            // Nombre de la habilidad.
            context.drawTextWithShadow(
                    client.textRenderer,
                    Text.literal(NAMES[i]),
                    x + 32,
                    y + 8,
                    WHITE
            );

            // Tecla correspondiente.
            context.fill(
                    x + 105, y + 3,
                    x + 128, y + 21,
                    BORDER
            );

            context.drawCenteredTextWithShadow(
                    client.textRenderer,
                    Text.literal(KEYS[i]),
                    x + 116,
                    y + 8,
                    WHITE
            );
        }
    }
}

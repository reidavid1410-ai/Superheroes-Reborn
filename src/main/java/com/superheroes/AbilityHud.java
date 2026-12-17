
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
    private static final int COOLDOWN = 0xAA080D13;

    private static int webCooldownTicks = 0;

    private static final String[] ARC_ICONS = {"✦", "↑"};
    private static final String[] ARC_NAMES = {"REPULSORES", "VUELO"};
    private static final String[] ARC_KEYS = {"G", "ESP"};

    private static final String[] SPIDER_ICONS = {"◎", "⌁"};
    private static final String[] SPIDER_NAMES = {"TELARAÑA", "BALANCEO"};
    private static final String[] SPIDER_KEYS = {"RMB", "R"};

    public static void initialize() {
        HudRenderCallback.EVENT.register(
                (drawContext, tickCounter) -> render(drawContext)
        );
    }

    public static void startWebCooldown() {
        webCooldownTicks = 12;
    }

    public static void tick() {
        if (webCooldownTicks > 0) {
            webCooldownTicks--;
        }
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.options.hudHidden) {
            return;
        }

        boolean hasReactor =
                EquipmentVisuals.hasArcReactor(client.player.getUuid());

        boolean hasWebShooters =
                EquipmentVisuals.hasWebShooters(client.player.getUuid());

        if (!hasReactor && !hasWebShooters) {
            return;
        }

        String[] icons;
        String[] names;
        String[] keys;

        if (hasReactor) {
            icons = ARC_ICONS;
            names = ARC_NAMES;
            keys = ARC_KEYS;
        } else {
            icons = SPIDER_ICONS;
            names = SPIDER_NAMES;
            keys = SPIDER_KEYS;
        }

        int x = 8;
        int startY = client.getWindow().getScaledHeight() - 62;

        for (int i = 0; i < icons.length; i++) {
            int y = startY + i * 27;

            context.fill(x, y, x + 132, y + 24, PANEL);
            context.fill(x, y, x + 2, y + 24, BORDER);

            context.fill(
                    x + 5, y + 2,
                    x + 27, y + 22,
                    ICON_BG
            );

            context.drawCenteredTextWithShadow(
                    client.textRenderer,
                    Text.literal(icons[i]),
                    x + 16,
                    y + 7,
                    CYAN
            );

            context.drawTextWithShadow(
                    client.textRenderer,
                    Text.literal(names[i]),
                    x + 32,
                    y + 8,
                    WHITE
            );

            context.fill(
                    x + 105, y + 3,
                    x + 128, y + 21,
                    BORDER
            );

            context.drawCenteredTextWithShadow(
                    client.textRenderer,
                    Text.literal(keys[i]),
                    x + 116,
                    y + 8,
                    WHITE
            );

            if (!hasReactor && i == 0 && webCooldownTicks > 0) {
                context.fill(
                        x + 5, y + 2,
                        x + 27, y + 22,
                        COOLDOWN
                );

                String remaining = String.format(
                        java.util.Locale.ROOT,
                        "%.1f",
                        webCooldownTicks / 20.0
                );

                context.drawTextWithShadow(
                        client.textRenderer,
                        Text.literal(remaining + "s"),
                        x + 34,
                        y + 8,
                        CYAN
                );
            }
        }
    }
}

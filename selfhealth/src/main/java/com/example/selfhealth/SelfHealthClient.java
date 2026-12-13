package com.example.selfhealth;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class SelfHealthClient implements ClientModInitializer {

    private static final int OFFSET_Y = 14;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CROSSHAIR,
                Identifier.of("selfhealth", "health_indicator"),
                (context, tickCounter) -> render(context)
        );
    }

    private void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.options.hudHidden || player.isSpectator()) return;

        float health = player.getHealth();
        float max = player.getMaxHealth();
        float absorption = player.getAbsorptionAmount();

        float ratio = MathHelper.clamp(health / max, 0f, 1f);
        int r = (int) (255 * Math.min(1f, (1f - ratio) * 2f));
        int g = (int) (255 * Math.min(1f, ratio * 2f));
        int color = 0xFF000000 | (r << 16) | (g << 8);

        TextRenderer tr = mc.textRenderer;
        String main = "\u2764 " + fmt(health) + " / " + fmt(max);
        String abs = absorption > 0 ? "  +" + fmt(absorption) : "";

        int mainW = tr.getWidth(main);
        int absW = tr.getWidth(abs);
        int x = context.getScaledWindowWidth() / 2 - (mainW + absW) / 2;
        int y = context.getScaledWindowHeight() / 2 + OFFSET_Y;

        context.drawTextWithShadow(tr, main, x, y, color);
        if (absorption > 0) {
            context.drawTextWithShadow(tr, abs, x + mainW, y, 0xFFFFD700);
        }
    }

    private static String fmt(float v) {
        return (v == (int) v) ? String.valueOf((int) v) : String.format("%.1f", v);
    }
}

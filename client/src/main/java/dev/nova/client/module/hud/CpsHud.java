package dev.nova.client.module.hud;

import dev.nova.client.module.HudModule;
import dev.nova.client.util.CpsTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class CpsHud extends HudModule {
    public CpsHud() { super("cps_hud", "CPS", 0.01, 0.13); }

    private String text() { return "CPS: " + CpsTracker.left() + " | " + CpsTracker.right(); }

    @Override public int width() { return MinecraftClient.getInstance().textRenderer.getWidth(text()) + 4; }
    @Override public int height() { return 12; }

    @Override
    public void render(DrawContext ctx, float tickDelta) {
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text(), 2, 2, color.get());
    }
}

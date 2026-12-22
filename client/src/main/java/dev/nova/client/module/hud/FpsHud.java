package dev.nova.client.module.hud;

import dev.nova.client.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class FpsHud extends HudModule {
    public FpsHud() { super("fps_hud", "FPS", 0.01, 0.01); }

    private String text() { return MinecraftClient.getInstance().getCurrentFps() + " FPS"; }

    @Override public int width() { return MinecraftClient.getInstance().textRenderer.getWidth(text()) + 4; }
    @Override public int height() { return 12; }

    @Override
    public void render(DrawContext ctx, float tickDelta) {
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text(), 2, 2, color.get());
    }
}

package dev.nova.client.module.hud;

import dev.nova.client.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

public class CoordsHud extends HudModule {
    public CoordsHud() { super("coords_hud", "Koordinat", 0.01, 0.07); }

    private String text() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return "XYZ: -";
        return String.format("XYZ: %d %d %d (%s)", (int) Math.floor(p.getX()), (int) Math.floor(p.getY()),
                (int) Math.floor(p.getZ()), p.getHorizontalFacing().getName());
    }

    @Override public int width() { return MinecraftClient.getInstance().textRenderer.getWidth(text()) + 4; }
    @Override public int height() { return 12; }

    @Override
    public void render(DrawContext ctx, float tickDelta) {
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text(), 2, 2, color.get());
    }
}

package dev.nova.client.hud;

import dev.nova.client.NovaClient;
import dev.nova.client.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/**
 * HUD cizim mimarisi:
 *  - Fabric'in HudRenderCallback'ine TEK kayit (NovaClient).
 *  - Her aktif HudModule icin: push -> translate(ekran orani * boyut) -> scale -> module.render -> pop.
 *  - Modul kendi (0,0) orijininde cizer; konum/olcek mantigi burada, modullerde degil.
 */
public final class HudRenderer {
    private HudRenderer() {}

    public static void render(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden || mc.player == null) return; // F1
        for (HudModule m : NovaClient.modules().huds()) {
            if (m.isEnabled()) draw(ctx, m, tickDelta);
        }
    }

    private static void draw(DrawContext ctx, HudModule m, float tickDelta) {
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        float s = m.scale.get().floatValue();
        float px = (float) (m.x.get() * Math.max(0, sw - m.width() * s));
        float py = (float) (m.y.get() * Math.max(0, sh - m.height() * s));
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(px, py, 0);
        ms.scale(s, s, 1f);
        m.render(ctx, tickDelta);
        ms.pop();
    }

    /** Duzenleyici icin: modulun ekran sinirlari {x, y, w, h}. */
    public static int[] bounds(HudModule m, int sw, int sh) {
        float s = m.scale.get().floatValue();
        int w = Math.round(m.width() * s), h = Math.round(m.height() * s);
        int px = (int) (m.x.get() * Math.max(0, sw - w));
        int py = (int) (m.y.get() * Math.max(0, sh - h));
        return new int[]{px, py, w, h};
    }
}

package dev.nova.client.gui;

import dev.nova.client.NovaClient;
import dev.nova.client.hud.HudRenderer;
import dev.nova.client.module.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Surukle-birak HUD duzenleyici. Modulleri HUD'un kendisi cizer (ekran acikken de gorunur);
 * bu ekran sadece cerceve, surukleme ve olcek butonlarini ekler.
 * Mobil: +/- butonlari; masaustu: fare tekerlegi de olcekler.
 */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudModule selected;
    private double grabDx, grabDy;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD duzenle"));
        this.parent = parent;
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { NovaClient.config().saveActive(); }
    @Override public void close() { client.setScreen(parent); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x55000000);
        for (HudModule m : NovaClient.modules().huds()) {
            if (!m.isEnabled()) continue;
            int[] b = HudRenderer.bounds(m, width, height);
            ctx.drawBorder(b[0] - 1, b[1] - 1, b[2] + 2, b[3] + 2, m == selected ? 0xFF4FC3F7 : 0x88FFFFFF);
            ctx.drawText(textRenderer, m.name, b[0], b[1] - 10, 0xFFAAAAAA, false);
        }
        int cx = width / 2;
        ctx.drawCenteredTextWithShadow(textRenderer, "Surukleyerek tasi - +/- ile olcekle", cx, 8, 0xFFFFFFFF);
        button(ctx, cx - 60, height - 28, 28, 20, "-");
        button(ctx, cx - 28, height - 28, 28, 20, "+");
        button(ctx, cx + 8, height - 28, 52, 20, "Bitti");
        super.render(ctx, mx, my, delta);
    }

    private void button(DrawContext ctx, int x, int y, int w, int h, String label) {
        ctx.fill(x, y, x + w, y + h, 0xFF1E88B5);
        ctx.drawText(textRenderer, label, x + (w - textRenderer.getWidth(label)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, false);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        int cx = width / 2, by = height - 28;
        if (in(mx, my, cx - 60, by, 28, 20)) { rescale(-0.1); return true; }
        if (in(mx, my, cx - 28, by, 28, 20)) { rescale(+0.1); return true; }
        if (in(mx, my, cx + 8, by, 52, 20)) { close(); return true; }
        for (HudModule m : NovaClient.modules().huds()) {
            if (!m.isEnabled()) continue;
            int[] b = HudRenderer.bounds(m, width, height);
            if (in(mx, my, b[0], b[1], b[2], b[3])) {
                selected = m; grabDx = mx - b[0]; grabDy = my - b[1];
                return true;
            }
        }
        selected = null;
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (selected == null) return super.mouseDragged(mx, my, btn, dx, dy);
        int[] b = HudRenderer.bounds(selected, width, height);
        double spanX = Math.max(1, width - b[2]), spanY = Math.max(1, height - b[3]);
        selected.x.set((mx - grabDx) / spanX);
        selected.y.set((my - grabDy) / spanY);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (selected != null) { rescale(vertical > 0 ? 0.1 : -0.1); return true; }
        return super.mouseScrolled(mx, my, horizontal, vertical);
    }

    private void rescale(double d) {
        if (selected != null) selected.scale.set(Math.round((selected.scale.get() + d) * 10.0) / 10.0);
    }
}

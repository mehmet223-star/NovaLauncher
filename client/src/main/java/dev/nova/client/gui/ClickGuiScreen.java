package dev.nova.client.gui;

import dev.nova.client.NovaClient;
import dev.nova.client.config.ConfigManager;
import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;

/**
 * Sade ClickGUI. Cizim sirasinda "Region" listesi uretilir; tiklama/surukleme ayni listeyi kullanir
 * (cizim ve hit-test hic ayrismaz). Dokunmatik icin satirlar buyuk tutuldu.
 *   Sol: kategori sekmeleri + modul listesi (satira dokun = sec, kutuya dokun = ac/kapa)
 *   Sag: secili modulun ayarlari (bool / slider / renk)
 *   Alt: profil kaydet/yukle + HUD duzenleyici
 */
public class ClickGuiScreen extends Screen {
    private static final int[] PALETTE = {
            0xFFFFFFFF, 0xFF4FC3F7, 0xFF7C4DFF, 0xFF9BE08F, 0xFFFFC857, 0xFFFF6B6B, 0xFFFF8AD8
    };
    private static final int ROW = 22;

    private record Region(int x, int y, int w, int h, DoubleConsumer onPress, boolean draggable) {
        boolean hit(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Region> regions = new ArrayList<>();
    private Region dragging;
    private Category category = Category.HUD;
    private Module selected;
    private int profileIdx;
    private String status = "";

    public ClickGuiScreen() { super(Text.literal("Nova")); }

    @Override public boolean shouldPause() { return false; }

    @Override
    protected void init() {
        List<String> profiles = NovaClient.config().listProfiles();
        profileIdx = Math.max(0, profiles.indexOf(NovaClient.config().activeProfile()));
    }

    @Override
    public void removed() { NovaClient.config().saveActive(); }

    // ---------- cizim ----------

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        regions.clear();
        ctx.fill(0, 0, width, height, 0xAA05080C);
        ctx.drawTextWithShadow(textRenderer, "NOVA CLIENT", 16, 6, 0xFF4FC3F7);

        // kategori sekmeleri
        int tx = 16;
        for (Category c : Category.values()) {
            final Category cc = c;
            button(ctx, tx, 18, 72, 18, c.label, c == category ? 0xFF1E88B5 : 0xFF1B2530, () -> { category = cc; selected = null; });
            tx += 76;
        }

        // modul listesi
        int y = 42;
        for (Module m : NovaClient.modules().in(category)) {
            final Module mm = m;
            boolean sel = m == selected;
            ctx.fill(16, y, 176, y + ROW - 2, sel ? 0xFF243546 : 0xFF131A22);
            ctx.drawTextWithShadow(textRenderer, m.name, 22, y + 7, 0xFFE6EDF3);
            region(16, y, 120, ROW - 2, mx -> selected = mm);
            button(ctx, 140, y + 2, 32, ROW - 6, m.isEnabled() ? "ON" : "OFF", m.isEnabled() ? 0xFF2E7D32 : 0xFF5A2A2A, mm::toggle);
            y += ROW;
        }

        // ayar paneli
        if (selected != null) drawSettings(ctx, 188, 42, Math.min(280, width - 204));

        // alt cubuk: profil + HUD duzenleyici
        drawBottomBar(ctx);

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawSettings(DrawContext ctx, int x, int y, int w) {
        ctx.drawTextWithShadow(textRenderer, selected.name + " ayarlari", x, y - 12, 0xFF8B98A5);
        for (Setting<?> s : selected.settings()) {
            if (s.isBool()) {
                @SuppressWarnings("unchecked") Setting<Boolean> b = (Setting<Boolean>) s;
                ctx.drawTextWithShadow(textRenderer, s.label, x, y + 7, 0xFFE6EDF3);
                button(ctx, x + w - 40, y + 2, 40, ROW - 4, b.get() ? "ON" : "OFF", b.get() ? 0xFF2E7D32 : 0xFF5A2A2A, () -> b.set(!b.get()));
                y += ROW;
            } else if (s.isNumber()) {
                @SuppressWarnings("unchecked") Setting<Double> n = (Setting<Double>) s;
                ctx.drawTextWithShadow(textRenderer, s.label + ": " + fmt(n.get()), x, y + 2, 0xFFE6EDF3);
                final int bx = x, bw = w;
                ctx.fill(bx, y + 14, bx + bw, y + 20, 0xFF1B2530);
                double t = (n.get() - n.min) / (n.max - n.min);
                ctx.fill(bx, y + 14, bx + (int) (bw * t), y + 20, 0xFF4FC3F7);
                regions.add(new Region(bx, y + 10, bw, 14, mx -> {
                    double v = n.min + Math.max(0, Math.min(1, (mx - bx) / bw)) * (n.max - n.min);
                    n.set(Math.round(v * 100.0) / 100.0);
                }, true));
                y += ROW + 6;
            } else if (s.isColor()) {
                @SuppressWarnings("unchecked") Setting<Integer> c = (Setting<Integer>) s;
                ctx.drawTextWithShadow(textRenderer, s.label, x, y + 2, 0xFFE6EDF3);
                int sx = x;
                for (int col : PALETTE) {
                    final int cc = col;
                    ctx.fill(sx, y + 12, sx + 18, y + 28, col);
                    if (c.get() == col) ctx.drawBorder(sx - 1, y + 11, 20, 18, 0xFFFFFFFF);
                    region(sx, y + 12, 18, 16, mx -> c.set(cc));
                    sx += 22;
                }
                y += ROW + 8;
            }
        }
    }

    private void drawBottomBar(DrawContext ctx) {
        ConfigManager cfg = NovaClient.config();
        List<String> profiles = cfg.listProfiles();
        String name = profiles.get(Math.min(profileIdx, profiles.size() - 1));
        int y = height - 26;
        ctx.drawTextWithShadow(textRenderer, "Profil:", 16, y + 6, 0xFF8B98A5);
        button(ctx, 62, y, 18, 20, "<", 0xFF1B2530, () -> profileIdx = (profileIdx - 1 + profiles.size()) % profiles.size());
        ctx.drawTextWithShadow(textRenderer, name, 86, y + 6, 0xFFFFFFFF);
        int nx = 86 + textRenderer.getWidth(name) + 6;
        button(ctx, nx, y, 18, 20, ">", 0xFF1B2530, () -> profileIdx = (profileIdx + 1) % profiles.size());
        button(ctx, nx + 24, y, 50, 20, "Kaydet", 0xFF1E88B5, () -> status = cfg.saveProfile(name) ? "Kaydedildi" : "Kayit hatasi");
        button(ctx, nx + 78, y, 50, 20, "Yukle", 0xFF1E88B5, () -> status = cfg.loadProfile(name) ? "Yuklendi" : "Profil yok");
        button(ctx, nx + 132, y, 80, 20, "HUD duzenle", 0xFF7C4DFF, () -> client.setScreen(new HudEditorScreen(this)));
        ctx.drawTextWithShadow(textRenderer, status, nx + 218, y + 6, 0xFF9BE08F);
    }

    // ---------- yardimcilar ----------

    private void region(int x, int y, int w, int h, DoubleConsumer r) { regions.add(new Region(x, y, w, h, r, false)); }

    private void button(DrawContext ctx, int x, int y, int w, int h, String label, int bg, Runnable action) {
        ctx.fill(x, y, x + w, y + h, bg);
        ctx.drawText(textRenderer, label, x + (w - textRenderer.getWidth(label)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, false);
        region(x, y, w, h, mx -> action.run());
    }

    private static String fmt(double v) { return Math.abs(v) >= 10 ? String.format("%.0f", v) : String.format("%.2f", v); }

    // ---------- girdi ----------

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = regions.size() - 1; i >= 0; i--) {
            Region r = regions.get(i);
            if (r.hit(mx, my)) {
                r.onPress.accept(mx);
                if (r.draggable) dragging = r;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) { dragging.onPress.accept(mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }
}

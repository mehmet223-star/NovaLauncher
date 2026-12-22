package dev.nova.client.module;

import dev.nova.client.setting.Setting;
import net.minecraft.client.gui.DrawContext;

/**
 * Ekranda cizilen modul. Konum EKRAN ORANI olarak saklanir (0..1) -> her cozunurlukte
 * ayni yerde durur (mobilde ekran/GUI olcegi cok degisir). Cizim (0,0) orijininde yapilir;
 * HudRenderer translate + scale uygular.
 */
public abstract class HudModule extends Module {
    public final Setting<Double> x, y, scale;
    public final Setting<Integer> color;

    protected HudModule(String id, String name, double defX, double defY) {
        super(id, name, Category.HUD, true);
        x = add(Setting.number("x", "X", defX, 0, 1));
        y = add(Setting.number("y", "Y", defY, 0, 1));
        scale = add(Setting.number("scale", "Olcek", 1.0, 0.5, 3.0));
        color = add(Setting.color("color", "Renk", 0xFFFFFFFF));
    }

    /** Olcek 1.0 iken piksel boyutu. */
    public abstract int width();
    public abstract int height();

    /** (0,0) = modulun sol ustu. */
    public abstract void render(DrawContext ctx, float tickDelta);
}

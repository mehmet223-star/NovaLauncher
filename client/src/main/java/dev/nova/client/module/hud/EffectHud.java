package dev.nova.client.module.hud;

import dev.nova.client.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.ArrayList;
import java.util.List;

public class EffectHud extends HudModule {
    public EffectHud() { super("effect_hud", "Efektler", 0.01, 0.3); }

    private List<String> lines() {
        List<String> out = new ArrayList<>();
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return out;
        for (StatusEffectInstance e : p.getStatusEffects()) {
            int sec = e.isInfinite() ? -1 : e.getDuration() / 20;
            String time = sec < 0 ? "**" : String.format("%d:%02d", sec / 60, sec % 60);
            out.add(e.getEffectType().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
        }
        return out;
    }

    @Override
    public int width() {
        var f = MinecraftClient.getInstance().textRenderer;
        int w = 60;
        for (String l : lines()) w = Math.max(w, f.getWidth(l) + 4);
        return w;
    }

    @Override public int height() { return Math.max(1, lines().size()) * 11 + 2; }

    @Override
    public void render(DrawContext ctx, float tickDelta) {
        var f = MinecraftClient.getInstance().textRenderer;
        int y = 2;
        for (String l : lines()) { ctx.drawTextWithShadow(f, l, 2, y, color.get()); y += 11; }
    }
}

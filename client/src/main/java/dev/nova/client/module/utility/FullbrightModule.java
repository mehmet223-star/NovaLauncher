package dev.nova.client.module.utility;

import dev.nova.client.mixin.SimpleOptionAccessor;
import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;

/**
 * Gamma'yi vanilla ust sinirinin ustune ceker (SimpleOption.value'ya dogrudan yazar).
 * Not: bazi sunucular fullbright'i kural disi sayar; kullanici sorumlulugundadir.
 * Ilk uygulama tick'e ertelenir (config yuklenirken options henuz hazir olmayabilir).
 */
public class FullbrightModule extends Module {
    public final Setting<Double> gamma = add(Setting.number("gamma", "Parlaklik", 12.0, 2.0, 16.0));

    private boolean applied;
    private double previous = 1.0;

    public FullbrightModule() { super("fullbright", "Fullbright", Category.UTILITY, false); }

    @Override protected void onEnable() { applied = false; }

    @Override
    protected void onDisable() {
        if (applied) write(MinecraftClient.getInstance().options, previous);
        applied = false;
    }

    @Override
    public void tick() {
        GameOptions o = MinecraftClient.getInstance().options;
        if (o == null) return;
        if (!applied) {
            previous = Math.min(1.0, o.getGamma().getValue());
            applied = true;
        }
        if (o.getGamma().getValue() != gamma.get()) write(o, gamma.get());
    }

    @SuppressWarnings("unchecked")
    private static void write(GameOptions o, double v) {
        if (o == null) return;
        ((SimpleOptionAccessor<Double>) (Object) o.getGamma()).nova$setValue(v);
    }
}

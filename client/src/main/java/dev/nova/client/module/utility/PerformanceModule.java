package dev.nova.client.module.utility;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

/**
 * "FPS boost" on ayari: render mesafesi, simulasyon, entity mesafesi, parcacik, grafik modu.
 * Kapatinca onceki degerler geri yuklenir. Ayarlar degisince yeniden uygulanir.
 * Gercek buyuk kazanc icin Sodium/Lithium gibi modlari ayrica paketleyin (README).
 */
public class PerformanceModule extends Module {
    public final Setting<Double> viewDistance = add(Setting.number("view_distance", "Render mesafesi", 8, 2, 32));
    public final Setting<Double> simDistance = add(Setting.number("sim_distance", "Simulasyon mesafesi", 6, 5, 32));
    public final Setting<Double> entityScale = add(Setting.number("entity_scale", "Entity mesafesi", 0.5, 0.5, 5.0));
    public final Setting<Boolean> minimalParticles = add(Setting.bool("min_particles", "Az parcacik", true));
    public final Setting<Boolean> fastGraphics = add(Setting.bool("fast_graphics", "Hizli grafik", true));

    private boolean applied;
    private String lastSignature = "";
    private int prevView, prevSim;
    private double prevEntity;
    private ParticlesMode prevParticles;
    private GraphicsMode prevGraphics;

    public PerformanceModule() { super("performance", "FPS Optimizasyonu", Category.UTILITY, false); }

    @Override protected void onEnable() { applied = false; lastSignature = ""; }

    @Override
    protected void onDisable() {
        GameOptions o = MinecraftClient.getInstance().options;
        if (applied && o != null) {
            o.getViewDistance().setValue(prevView);
            o.getSimulationDistance().setValue(prevSim);
            o.getEntityDistanceScaling().setValue(prevEntity);
            o.getParticles().setValue(prevParticles);
            o.getGraphicsMode().setValue(prevGraphics);
        }
        applied = false;
    }

    @Override
    public void tick() {
        GameOptions o = MinecraftClient.getInstance().options;
        if (o == null) return;
        if (!applied) {
            prevView = o.getViewDistance().getValue();
            prevSim = o.getSimulationDistance().getValue();
            prevEntity = o.getEntityDistanceScaling().getValue();
            prevParticles = o.getParticles().getValue();
            prevGraphics = o.getGraphicsMode().getValue();
            applied = true;
        }
        String sig = viewDistance.get() + "|" + simDistance.get() + "|" + entityScale.get() + "|"
                + minimalParticles.get() + "|" + fastGraphics.get();
        if (sig.equals(lastSignature)) return; // her tick'te degil, sadece degisince uygula
        lastSignature = sig;

        o.getViewDistance().setValue(viewDistance.get().intValue());
        o.getSimulationDistance().setValue(simDistance.get().intValue());
        o.getEntityDistanceScaling().setValue(entityScale.get());
        o.getParticles().setValue(minimalParticles.get() ? ParticlesMode.MINIMAL : prevParticles);
        o.getGraphicsMode().setValue(fastGraphics.get() ? GraphicsMode.FAST : prevGraphics);
    }
}

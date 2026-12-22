package dev.nova.client.module;

import dev.nova.client.setting.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Her ozellik bir Module'dur: ac/kapa + ayar listesi. HUD ve utility ayni tabani paylasir. */
public abstract class Module {
    public final String id;
    public final String name;
    public final Category category;
    private boolean enabled;
    private final List<Setting<?>> settings = new ArrayList<>();

    protected Module(String id, String name, Category category, boolean defaultEnabled) {
        this.id = id; this.name = name; this.category = category; this.enabled = defaultEnabled;
    }

    protected <T extends Setting<?>> T add(T s) { settings.add(s); return s; }

    public List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }
    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean on) {
        if (on == enabled) return;
        enabled = on;
        if (on) onEnable(); else onDisable();
    }

    /** Config yuklenirken olay tetiklemeden durumu ayarlar; ardindan onEnable cagrilir. */
    public void restoreEnabled(boolean on) {
        enabled = false;
        setEnabled(on);
    }

    public void toggle() { setEnabled(!enabled); }

    protected void onEnable() {}
    protected void onDisable() {}
    /** Her client tick'inde, sadece aktifken cagrilir. */
    public void tick() {}
}

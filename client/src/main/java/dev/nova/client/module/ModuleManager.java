package dev.nova.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void register(Module m) { modules.add(m); }

    public List<Module> all() { return Collections.unmodifiableList(modules); }

    public List<Module> in(Category c) {
        return modules.stream().filter(m -> m.category == c).toList();
    }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules) if (type.isInstance(m)) return type.cast(m);
        return null;
    }

    public List<HudModule> huds() {
        List<HudModule> out = new ArrayList<>();
        for (Module m : modules) if (m instanceof HudModule h) out.add(h);
        return out;
    }

    public void tick() {
        for (Module m : modules) if (m.isEnabled()) m.tick();
    }
}

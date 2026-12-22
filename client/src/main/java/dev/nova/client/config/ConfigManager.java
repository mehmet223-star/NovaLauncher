package dev.nova.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.nova.client.module.Module;
import dev.nova.client.module.ModuleManager;
import dev.nova.client.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Ayarlar JSON olarak: .minecraft/config/nova/profiles/<ad>.json
 * Aktif profil adi: config/nova/active.txt. Bilinmeyen/eksik anahtarlar varsayilana duser.
 *
 * Dosya bicimi:
 * { "modules": { "fps_hud": { "enabled": true, "settings": { "x": 0.01, "color": -1 } } } }
 */
public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final ModuleManager modules;
    private final Path dir = FabricLoader.getInstance().getConfigDir().resolve("nova");
    private final Path profilesDir = dir.resolve("profiles");
    private String active = "default";

    public ConfigManager(ModuleManager modules) { this.modules = modules; }

    public String activeProfile() { return active; }

    // ---- profil islemleri ----

    public List<String> listProfiles() {
        try (Stream<Path> s = Files.exists(profilesDir) ? Files.list(profilesDir) : Stream.empty()) {
            List<String> names = s.map(p -> p.getFileName().toString())
                    .filter(n -> n.endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5))
                    .sorted().toList();
            return names.isEmpty() ? List.of("default") : names;
        } catch (IOException e) {
            return List.of("default");
        }
    }

    public void loadActive() {
        try {
            Path a = dir.resolve("active.txt");
            if (Files.exists(a)) active = sanitize(Files.readString(a).trim());
        } catch (IOException ignored) {}
        loadProfile(active);
    }

    public void saveActive() { saveProfile(active); }

    public boolean saveProfile(String name) {
        name = sanitize(name);
        try {
            Files.createDirectories(profilesDir);
            Path tmp = profilesDir.resolve(name + ".json.tmp");
            Files.writeString(tmp, GSON.toJson(snapshot()));
            Files.move(tmp, profilesDir.resolve(name + ".json"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(dir.resolve("active.txt"), name);
            active = name;
            return true;
        } catch (IOException e) {
            System.err.println("[Nova] Config yazilamadi: " + e);
            return false;
        }
    }

    public boolean loadProfile(String name) {
        name = sanitize(name);
        Path f = profilesDir.resolve(name + ".json");
        if (!Files.exists(f)) return false;
        try {
            apply(GSON.fromJson(Files.readString(f), JsonObject.class));
            active = name;
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("active.txt"), name);
            return true;
        } catch (Exception e) {
            System.err.println("[Nova] Config okunamadi (" + name + "): " + e);
            return false;
        }
    }

    // ---- serilestirme ----

    private JsonObject snapshot() {
        JsonObject root = new JsonObject();
        JsonObject mods = new JsonObject();
        for (Module m : modules.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            JsonObject st = new JsonObject();
            for (Setting<?> s : m.settings()) st.add(s.key, GSON.toJsonTree(s.get()));
            o.add("settings", st);
            mods.add(m.id, o);
        }
        root.add("modules", mods);
        return root;
    }

    private void apply(JsonObject root) {
        if (root == null || !root.has("modules")) return;
        JsonObject mods = root.getAsJsonObject("modules");
        for (Module m : modules.all()) {
            if (!mods.has(m.id)) continue;
            JsonObject o = mods.getAsJsonObject(m.id);
            if (o.has("enabled")) m.restoreEnabled(o.get("enabled").getAsBoolean());
            if (!o.has("settings")) continue;
            JsonObject st = o.getAsJsonObject("settings");
            for (Setting<?> s : m.settings()) {
                JsonElement el = st.get(s.key);
                if (el == null || el.isJsonNull()) continue;
                try { s.set(GSON.fromJson(el, s.type())); } catch (Exception ignored) {}
            }
        }
    }

    private static String sanitize(String n) {
        String s = n == null ? "" : n.replaceAll("[^A-Za-z0-9_-]", "");
        return s.isEmpty() ? "default" : s;
    }
}

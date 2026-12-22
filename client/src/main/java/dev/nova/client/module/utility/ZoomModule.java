package dev.nova.client.module.utility;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.Setting;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * FOV'u carpanla bolerek yakinlastirir (GameRendererMixin#getFov).
 * Mobil icin varsayilan "toggle" modu: tusa bir kez bas = ac, tekrar bas = kapat.
 * (Pojav tarzi ekran ustu kontrol butonuna bu tus atanir.)
 */
public class ZoomModule extends Module {
    public final Setting<Double> factor = add(Setting.number("factor", "Yakinlastirma", 4.0, 1.5, 10.0));
    public final Setting<Boolean> toggleMode = add(Setting.bool("toggle", "Toggle modu", true));

    private final KeyBinding key = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.nova.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.nova"));
    private boolean active;

    public ZoomModule() { super("zoom", "Zoom", Category.UTILITY, true); }

    public boolean isActive() { return isEnabled() && active; }
    public double divisor() { return factor.get(); }

    @Override protected void onDisable() { active = false; }

    @Override
    public void tick() {
        if (toggleMode.get()) {
            while (key.wasPressed()) active = !active;
        } else {
            active = key.isPressed();
        }
    }
}

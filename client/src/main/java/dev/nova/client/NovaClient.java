package dev.nova.client;

import dev.nova.client.config.ConfigManager;
import dev.nova.client.gui.ClickGuiScreen;
import dev.nova.client.hud.HudRenderer;
import dev.nova.client.module.ModuleManager;
import dev.nova.client.module.hud.ArmorHud;
import dev.nova.client.module.hud.CoordsHud;
import dev.nova.client.module.hud.CpsHud;
import dev.nova.client.module.hud.EffectHud;
import dev.nova.client.module.hud.FpsHud;
import dev.nova.client.module.hud.KeystrokesHud;
import dev.nova.client.module.utility.FullbrightModule;
import dev.nova.client.module.utility.PerformanceModule;
import dev.nova.client.module.utility.ZoomModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class NovaClient implements ClientModInitializer {
    private static final ModuleManager MODULES = new ModuleManager();
    private static ConfigManager config;

    public static ModuleManager modules() { return MODULES; }
    public static ConfigManager config() { return config; }

    @Override
    public void onInitializeClient() {
        // 1) moduller (yeni ozellik = buraya bir satir)
        MODULES.register(new FpsHud());
        MODULES.register(new CoordsHud());
        MODULES.register(new CpsHud());
        MODULES.register(new ArmorHud());
        MODULES.register(new EffectHud());
        MODULES.register(new KeystrokesHud());
        MODULES.register(new ZoomModule());
        MODULES.register(new FullbrightModule());
        MODULES.register(new PerformanceModule());

        // 2) ayarlar
        config = new ConfigManager(MODULES);
        config.loadActive();
        config.saveActive(); // ilk calistirmada varsayilan profil dosyasini olusturur

        // 3) giris: tus + /nova komutu (mobilde ekran ustu butona tus atanabilir)
        KeyBinding openGui = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.nova.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.nova"));
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("nova").executes(c -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    mc.send(() -> mc.setScreen(new ClickGuiScreen())); // sohbet kapandiktan sonra ac
                    return 1;
                })));

        // 4) dongu
        HudRenderCallback.EVENT.register(HudRenderer::render);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            MODULES.tick();
            while (openGui.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ClickGuiScreen());
            }
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> config.saveActive());
    }
}

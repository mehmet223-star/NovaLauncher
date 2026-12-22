package dev.nova.client.module.hud;

import dev.nova.client.module.HudModule;
import dev.nova.client.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;

/** W/A/S/D + Space + sol/sag tik. Basili tus parlar. */
public class KeystrokesHud extends HudModule {
    private static final int K = 22, GAP = 2;
    private final Setting<Integer> pressedColor = add(Setting.color("pressed_color", "Basili renk", 0xAAFFFFFF));

    public KeystrokesHud() { super("keystrokes_hud", "Keystrokes", 0.01, 0.6); }

    @Override public int width() { return K * 3 + GAP * 2; }
    @Override public int height() { return K * 4 + GAP * 3; }

    @Override
    public void render(DrawContext ctx, float tickDelta) {
        GameOptions o = MinecraftClient.getInstance().options;
        int step = K + GAP;
        key(ctx, "W", o.forwardKey, step, 0, K);
        key(ctx, "A", o.leftKey, 0, step, K);
        key(ctx, "S", o.backKey, step, step, K);
        key(ctx, "D", o.rightKey, step * 2, step, K);
        key(ctx, "LMB", o.attackKey, 0, step * 2, (K * 3 + GAP * 2 - GAP) / 2);
        key(ctx, "RMB", o.useKey, (K * 3 + GAP * 2 - GAP) / 2 + GAP, step * 2, (K * 3 + GAP * 2 - GAP) / 2);
        key(ctx, "SPACE", o.jumpKey, 0, step * 3, K * 3 + GAP * 2);
    }

    private void key(DrawContext ctx, String label, KeyBinding kb, int x, int y, int w) {
        boolean down = kb.isPressed();
        ctx.fill(x, y, x + w, y + K, down ? pressedColor.get() : 0x66000000);
        var f = MinecraftClient.getInstance().textRenderer;
        int tc = down ? 0xFF000000 : color.get();
        ctx.drawText(f, label, x + (w - f.getWidth(label)) / 2, y + (K - 8) / 2, tc, false);
    }
}

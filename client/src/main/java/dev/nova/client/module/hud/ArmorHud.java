package dev.nova.client.module.hud;

import dev.nova.client.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;

/** Kask->bot + eldeki esya, dikey liste; item ikonu + dayaniklilik cubugu. */
public class ArmorHud extends HudModule {
    public ArmorHud() { super("armor_hud", "Zirh", 0.98, 0.4); }

    @Override public int width() { return 18; }
    @Override public int height() { return 18 * 5; }

    @Override
    public void render(DrawContext ctx, float tickDelta) {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return;
        var font = MinecraftClient.getInstance().textRenderer;
        int row = 0;
        // armor listesi: 0=bot ... 3=kask; kaskla basla.
        for (int i = 3; i >= 0; i--) row = drawStack(ctx, font, p.getInventory().armor.get(i), row);
        drawStack(ctx, font, p.getMainHandStack(), row);
    }

    private int drawStack(DrawContext ctx, net.minecraft.client.font.TextRenderer font, ItemStack st, int row) {
        if (st.isEmpty()) return row + 1;
        int y = row * 18 + 1;
        ctx.drawItem(st, 1, y);
        ctx.drawItemInSlot(font, st, 1, y); // dayaniklilik cubugu + adet
        return row + 1;
    }
}

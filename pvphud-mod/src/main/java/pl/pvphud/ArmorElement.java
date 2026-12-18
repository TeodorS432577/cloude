package pl.pvphud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Zbroja i przedmiot w ręce z liczbą pozostałej wytrzymałości. */
public class ArmorElement extends HudElement {
    private static final int ROW = 16;
    private static final int ROWS = 5;
    private static final int PAD = 2;

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
    };
    private static final ItemStack[] PREVIEW = {
            new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE),
            new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_SWORD)
    };

    public ArmorElement(double defaultX, double defaultY) {
        super("armor", defaultX, defaultY);
    }

    @Override
    public boolean visible(MinecraftClient client, boolean preview) {
        if (preview) return true;
        if (client.player == null) return false;
        for (EquipmentSlot slot : SLOTS) {
            if (!client.player.getEquippedStack(slot).isEmpty()) return true;
        }
        return false;
    }

    @Override
    public int width(MinecraftClient client, boolean preview) {
        return PAD + 16 + 3 + client.textRenderer.getWidth("0000") + PAD;
    }

    @Override
    public int height(MinecraftClient client, boolean preview) {
        return ROWS * ROW + 2 * PAD;
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, int x, int y, boolean preview) {
        HudConfig cfg = HudConfig.get();
        if (cfg.background) ctx.fill(x, y, x + width(client, preview), y + height(client, preview), BG);
        ClientPlayerEntity player = client.player;

        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = player != null ? player.getEquippedStack(SLOTS[i]) : ItemStack.EMPTY;
            if (stack.isEmpty() && preview) stack = PREVIEW[i];
            if (stack.isEmpty()) continue;

            int ix = x + PAD;
            int iy = y + PAD + i * ROW;
            ctx.drawItem(stack, ix, iy);

            String text = null;
            int color = cfg.textColor();
            if (stack.isDamageable()) {
                int left = stack.getMaxDamage() - stack.getDamage();
                text = String.valueOf(left);
                float part = left / (float) stack.getMaxDamage();
                if (part < 0.1f) color = 0xFFFF5555;
                else if (part < 0.25f) color = 0xFFFFAA00;
            } else if (stack.getCount() > 1) {
                text = String.valueOf(stack.getCount());
            }
            if (text != null) ctx.drawTextWithShadow(client.textRenderer, text, ix + 16 + 3, iy + 4, color);
        }
    }
}

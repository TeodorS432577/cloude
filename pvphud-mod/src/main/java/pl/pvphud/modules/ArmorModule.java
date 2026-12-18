package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.HudModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting.Section;

import java.util.ArrayList;
import java.util.List;

/** Zbroja i przedmiot w ręce z pozostałą wytrzymałością. */
public class ArmorModule extends HudModule {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };

    private final BoolSetting hand = add(new BoolSetting("show_hand", Section.GENERAL, true));
    private final BoolSetting offhand = add(new BoolSetting("show_offhand", Section.GENERAL, false));
    private final ChoiceSetting durability = add(new ChoiceSetting("durability", Section.GENERAL, 0, "number", "percent", "hidden"));
    private final ChoiceSetting layout = add(new ChoiceSetting("layout", Section.GENERAL, 0, "vertical", "horizontal"));

    private final List<ItemStack> items = new ArrayList<>();
    private ItemStack[] preview;

    public ArmorModule() {
        super("armor", Category.HUD, Items.DIAMOND_CHESTPLATE, true, Pos.bottomRight(2, 2));
    }

    private ItemStack[] previewItems() {
        if (preview == null) {
            preview = new ItemStack[]{new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE),
                    new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS),
                    new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.GOLDEN_APPLE, 12)};
        }
        return preview;
    }

    @Override
    public void prepare(boolean preview) {
        items.clear();
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        for (int i = 0; i < SLOTS.length; i++) {
            if (i == 4 && !hand.on()) continue;
            if (i == 5 && !offhand.on()) continue;
            ItemStack s = p != null ? p.getEquippedStack(SLOTS[i]) : ItemStack.EMPTY;
            if (s.isEmpty() && preview) s = previewItems()[i];
            if (!s.isEmpty()) items.add(s);
        }
    }

    @Override
    public boolean visible(boolean preview) {
        return !items.isEmpty();
    }

    private boolean vertical() {
        return layout.is("vertical");
    }

    private int textWidth() {
        return durability.is("hidden") ? 0 : Gfx.textWidth(durability.is("percent") ? "100%" : "0000") + 3;
    }

    @Override
    public int width(boolean preview) {
        if (vertical()) return 3 + 16 + textWidth() + 3;
        return 3 + Math.max(1, items.size()) * 18 - 2 + 3;
    }

    @Override
    public int height(boolean preview) {
        if (vertical()) return 3 + Math.max(1, items.size()) * 18 - 2 + 3;
        return 3 + 16 + (durability.is("hidden") ? 0 : 7) + 3;
    }

    @Override
    public void render(Gfx g, boolean preview) {
        int w = width(preview);
        drawBackground(g, 0, 0, w, height(preview));
        boolean right = align() == RIGHT && vertical();
        for (int i = 0; i < items.size(); i++) {
            ItemStack s = items.get(i);
            int x = vertical() ? (right ? w - 3 - 16 : 3) : 3 + i * 18;
            int y = vertical() ? 3 + i * 18 : 3;
            g.item(s, x, y);
            String text = label(s);
            if (text == null) continue;
            int color = color(s);
            if (vertical()) {
                drawText(g, text, right ? x - 3 - Gfx.textWidth(text) : x + 19, y + 4, color);
            } else {
                g.push();
                g.translate(x + 8, y + 17);
                g.scale(0.6f);
                drawText(g, text, -Gfx.textWidth(text) / 2, 0, color);
                g.pop();
            }
        }
    }

    private String label(ItemStack s) {
        if (durability.is("hidden")) return null;
        if (s.isDamageable()) {
            int left = s.getMaxDamage() - s.getDamage();
            return durability.is("percent") ? Math.round(left * 100f / s.getMaxDamage()) + "%" : String.valueOf(left);
        }
        return s.getCount() > 1 ? String.valueOf(s.getCount()) : null;
    }

    private int color(ItemStack s) {
        if (s.isDamageable()) {
            float part = (s.getMaxDamage() - s.getDamage()) / (float) s.getMaxDamage();
            if (part < 0.1f) return 0xFFFF5555;
            if (part < 0.25f) return 0xFFFFAA00;
        }
        return -1;
    }
}

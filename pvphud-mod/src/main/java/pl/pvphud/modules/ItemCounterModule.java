package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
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
import java.util.Set;

/** Ile masz złotych jabłek, pereł, strzał i totemów. */
public class ItemCounterModule extends HudModule {
    private record Entry(BoolSetting setting, Set<Item> items, int previewCount) {
    }

    private record Shown(ItemStack icon, int count) {
    }

    private final List<Entry> entries = new ArrayList<>();
    private final ChoiceSetting layout = add(new ChoiceSetting("layout", Section.GENERAL, 0, "vertical", "horizontal"));
    private final List<Shown> shown = new ArrayList<>();

    public ItemCounterModule() {
        super("item_counter", Category.PVP, Items.GOLDEN_APPLE, false, Pos.bottomRight(2, 100));
        entries.add(new Entry(add(new BoolSetting("count_gapples", Section.GENERAL, true)),
                Set.of(Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE), 8));
        entries.add(new Entry(add(new BoolSetting("count_pearls", Section.GENERAL, true)), Set.of(Items.ENDER_PEARL), 16));
        entries.add(new Entry(add(new BoolSetting("count_arrows", Section.GENERAL, true)),
                Set.of(Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW), 64));
        entries.add(new Entry(add(new BoolSetting("count_totems", Section.GENERAL, false)), Set.of(Items.TOTEM_OF_UNDYING), 2));
    }

    @Override
    public void prepare(boolean preview) {
        shown.clear();
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        for (Entry e : entries) {
            if (!e.setting().on()) continue;
            int count = 0;
            if (p != null) {
                PlayerInventory inv = p.getInventory();
                for (int i = 0; i < inv.size(); i++) {
                    ItemStack s = inv.getStack(i);
                    if (e.items().contains(s.getItem())) count += s.getCount();
                }
            }
            if (count == 0 && preview) count = e.previewCount();
            if (count > 0) shown.add(new Shown(new ItemStack(e.items().iterator().next()), count));
        }
    }

    @Override
    public boolean visible(boolean preview) {
        return !shown.isEmpty();
    }

    private boolean vertical() {
        return layout.is("vertical");
    }

    private int entryWidth(Shown s) {
        return 18 + Gfx.textWidth(String.valueOf(s.count()));
    }

    @Override
    public int width(boolean preview) {
        if (vertical()) {
            int w = 0;
            for (Shown s : shown) w = Math.max(w, entryWidth(s));
            return 3 + w + 4;
        }
        int w = 0;
        for (Shown s : shown) w += entryWidth(s) + 6;
        return 3 + w - 6 + 4;
    }

    @Override
    public int height(boolean preview) {
        return vertical() ? 3 + Math.max(1, shown.size()) * 18 - 2 + 3 : 22;
    }

    @Override
    public void render(Gfx g, boolean preview) {
        int w = width(preview);
        drawBackground(g, 0, 0, w, height(preview));
        boolean right = align() == RIGHT && vertical();
        int x = 3, y = 3;
        for (Shown s : shown) {
            String count = String.valueOf(s.count());
            if (right) {
                g.item(s.icon(), w - 4 - 16, y);
                drawText(g, count, w - 4 - 18 - Gfx.textWidth(count), y + 4);
            } else {
                g.item(s.icon(), x, y);
                drawText(g, count, x + 18, y + 4);
            }
            if (vertical()) y += 18;
            else x += entryWidth(s) + 6;
        }
    }
}

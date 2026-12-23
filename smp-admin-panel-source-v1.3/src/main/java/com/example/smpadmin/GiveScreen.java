package com.example.smpadmin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Search for an item, click it, then give it to a player. */
public class GiveScreen extends PanelScreen {
    private static final int COLS = 10, ROWS = 4, CELL = 24;
    private final String startName;
    private EditBox player, amount, search;
    private final List<Item> matches = new ArrayList<>();
    private Item selected;
    private int page = 0;

    public GiveScreen(Screen parent, String startName) {
        super("Give Items", parent);
        this.startName = startName;
        status = "Click an item, then press Give";
    }

    @Override
    protected void layout() {
        player = box(player, "Player name", startName, 10, 36, 180, 17);
        amount = box(amount, "Amount", "1", 196, 36, 54, 4);
        search = box(search, "Search items...", "", 10, 60, 240, 40);
        search.setResponder(s -> { page = 0; filter(); });
        filter();
        button("<", 10, 184, 30, BLUE, () -> { if (page > 0) page--; });
        button(">", 44, 184, 30, BLUE, () -> { if (page < pages() - 1) page++; });
        button("Give", 92, 184, 76, GREEN, this::give);
        button("Back", 174, 184, 76, GREY, this::onClose);
    }

    private void filter() {
        String query = search.getValue().trim().toLowerCase(Locale.ROOT);
        matches.clear();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            String name = item.getDefaultInstance().getHoverName().getString().toLowerCase(Locale.ROOT);
            if (id.contains(query) || name.contains(query)) matches.add(item);
        }
    }

    private int pages() {
        return Math.max(1, (matches.size() + COLS * ROWS - 1) / (COLS * ROWS));
    }

    private Item itemAt(double x, double y) {
        double gx = x - (left + 10), gy = y - (top + 85);
        if (gx < 0 || gy < 0 || gx >= COLS * CELL || gy >= ROWS * CELL) return null;
        int index = page * COLS * ROWS + (int) (gy / CELL) * COLS + (int) (gx / CELL);
        return index < matches.size() ? matches.get(index) : null;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        Item item = itemAt(event.x(), event.y());
        if (item != null) {
            selected = item;
            status = "Selected " + item.getDefaultInstance().getHoverName().getString();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void give() {
        String name = player.getValue().trim();
        if (!validName(name)) status = "Enter a valid player name";
        else if (selected == null) status = "Click an item first";
        else if (!amount.getValue().matches("[1-9]\\d{0,3}")) status = "Amount must be 1 to 9999";
        else if (!ServerCommands.has("give")) status = "You don't have permission for /give";
        else run("give " + name + " " + BuiltInRegistries.ITEM.getKey(selected) + " " + amount.getValue());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        label(g, "Player", 10, 25);
        label(g, "Amount", 196, 25);
        for (int i = 0; i < COLS * ROWS; i++) {
            int x = left + 10 + (i % COLS) * CELL, y = top + 85 + (i / COLS) * CELL;
            int index = page * COLS * ROWS + i;
            Item item = index < matches.size() ? matches.get(index) : null;
            g.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1,
                    item != null && item == selected ? 0xFF7C3AED : 0x60000000);
            if (item != null) g.renderItem(new ItemStack(item), x + 4, y + 4);
        }
        Item hovered = itemAt(mouseX, mouseY);
        if (hovered != null) {
            String name = hovered.getDefaultInstance().getHoverName().getString();
            int w = font.width(name) + 6;
            int x = Math.min(mouseX + 8, width - w);
            // Drawn on a new layer so it sits above the item icons.
            g.nextStratum();
            g.fill(x, mouseY - 14, x + w, mouseY - 1, 0xF0000000);
            g.drawString(font, name, x + 3, mouseY - 11, 0xFFFFFFFF);
        }
    }
}

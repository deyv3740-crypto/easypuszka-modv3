package pl.easypuszka;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public enum CanType {
    CYTRYNOWA("Cytrynowa", Formatting.YELLOW, "puszka_cytrynowa"),
    TRUSKAWKOWA("Truskawkowa", Formatting.RED, "puszka_truskawkowa");

    public final String label;
    public final Formatting color;
    private final String modelName;

    CanType(String label, Formatting color, String modelName) {
        this.label = label;
        this.color = color;
        this.modelName = modelName;
    }

    /** Rozpoznaje rodzaj puszki po modelu przedmiotu (null = to nie nasza puszka). */
    public static CanType of(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        Identifier model = stack.get(DataComponentTypes.ITEM_MODEL);
        if (model == null || !EasyPuszkaClient.MOD_ID.equals(model.getNamespace())) {
            return null;
        }
        for (CanType type : values()) {
            if (type.modelName.equals(model.getPath())) {
                return type;
            }
        }
        return null;
    }

    /** Tworzy stack (1-64) puszek: szmaragd z nazwą, opisem i własnym modelem. */
    public ItemStack createStack(int count) {
        int amount = Math.max(1, Math.min(64, count));
        ItemStack stack = new ItemStack(Items.EMERALD, amount);

        stack.set(DataComponentTypes.CUSTOM_NAME,
                Text.literal("Puszka " + label).setStyle(Style.EMPTY.withColor(color).withItalic(false)));
        stack.set(DataComponentTypes.LORE, new LoreComponent(buildLore()));
        stack.set(DataComponentTypes.MAX_STACK_SIZE, 64);
        stack.set(DataComponentTypes.ITEM_MODEL, Identifier.of(EasyPuszkaClient.MOD_ID, modelName));
        return stack;
    }

    private List<Text> buildLore() {
        List<Text> lore = new ArrayList<>();
        lore.add(line(c("Jest to przedmiot zdobyty podczas", Formatting.GRAY)));
        lore.add(line(c("Strefy Napojowej 2026", Formatting.WHITE), c("!", Formatting.GRAY)));
        lore.add(Text.empty());
        lore.add(line(c(label + " ", Formatting.GRAY), c("waluta", color), c(" strefy, za którą", Formatting.GRAY)));
        lore.add(line(c("kupisz nagrody w ", Formatting.GRAY), c("Sklepie marzeń", Formatting.WHITE), c(".", Formatting.GRAY)));
        lore.add(Text.empty());
        lore.add(line(c("Kliknij ", Formatting.GRAY), c("prawym", Formatting.YELLOW),
                c(", aby wypić ", Formatting.GRAY), c("1 puszkę", Formatting.WHITE)));
        lore.add(line(c("i otrzymać ", Formatting.GRAY), c("Siłę II", Formatting.RED),
                c(" na ", Formatting.GRAY), c("2s", Formatting.WHITE), c(".", Formatting.GRAY)));
        lore.add(line(c("Kolejne puszki ", Formatting.GRAY), c("sumują", Formatting.YELLOW), c(" czas!", Formatting.GRAY)));
        lore.add(Text.empty());
        lore.add(line(c("Po zakończeniu wydarzenia", Formatting.RED)));
        lore.add(line(c("puszki znikają z ekwipunku!", Formatting.RED)));
        return lore;
    }

    private static Text line(Text... parts) {
        MutableText t = Text.literal("").setStyle(Style.EMPTY.withItalic(false));
        t.append(Text.literal("» ").formatted(Formatting.DARK_GRAY));
        for (Text p : parts) {
            t.append(p);
        }
        return t;
    }

    private static MutableText c(String s, Formatting f) {
        return Text.literal(s).formatted(f);
    }
}

package pl.easypuszka;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.IntConsumer;

public class PuszkaScreen extends Screen {
    private static CanType lastType = CanType.CYTRYNOWA;
    private static int lastAmount = 64;
    private static int lastRemoveAmount = 64;

    private CanType selected = lastType;
    private int amount = lastAmount;
    private int removeAmount = lastRemoveAmount;

    private ButtonWidget lemonButton;
    private ButtonWidget strawberryButton;

    public PuszkaScreen() {
        super(Text.literal("EasyPuszka"));
    }

    private int top() {
        return this.height / 2 - 102;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int t = top();

        lemonButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> select(CanType.CYTRYNOWA))
                .dimensions(cx - 100, t + 54, 98, 20).build());
        strawberryButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> select(CanType.TRUSKAWKOWA))
                .dimensions(cx + 2, t + 54, 98, 20).build());

        addDrawableChild(new AmountSlider(cx - 100, t + 78, 200, 20, "Ilość: ", amount, v -> {
            amount = v;
            lastAmount = v;
        }));
        addDrawableChild(ButtonWidget.builder(Text.literal("Daj puszki"), b -> give())
                .dimensions(cx - 100, t + 102, 200, 20).build());

        addDrawableChild(new AmountSlider(cx - 100, t + 134, 200, 20, "Do usunięcia: ", removeAmount, v -> {
            removeAmount = v;
            lastRemoveAmount = v;
        }));
        addDrawableChild(ButtonWidget.builder(Text.literal("Usuń puszki"), b -> remove(selected, removeAmount))
                .dimensions(cx - 100, t + 158, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Usuń wszystkie"), b -> remove(null, Integer.MAX_VALUE))
                .dimensions(cx + 2, t + 158, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), b -> this.close())
                .dimensions(cx - 100, t + 184, 200, 20).build());

        refreshButtons();
    }

    private void select(CanType type) {
        selected = type;
        lastType = type;
        refreshButtons();
    }

    private void refreshButtons() {
        lemonButton.setMessage(typeLabel(CanType.CYTRYNOWA));
        strawberryButton.setMessage(typeLabel(CanType.TRUSKAWKOWA));
    }

    private Text typeLabel(CanType type) {
        if (type == selected) {
            return Text.literal("[ " + type.label + " ]").formatted(type.color, Formatting.BOLD);
        }
        return Text.literal(type.label).formatted(Formatting.GRAY);
    }

    private void give() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) {
            return;
        }
        ItemStack stack = selected.createStack(amount);
        int requested = stack.getCount();
        mc.player.getInventory().insertStack(stack); // tylko po stronie klienta = ghost item
        int given = requested - stack.getCount();

        if (given <= 0) {
            mc.player.sendMessage(Text.literal("Brak miejsca w ekwipunku!").formatted(Formatting.RED), true);
        } else {
            mc.player.sendMessage(Text.literal("Dodano " + given + "x Puszka " + selected.label)
                    .formatted(selected.color), true);
        }
    }

    private void remove(CanType type, int max) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) {
            return;
        }
        int removed = GhostActions.removeCans(type, max);
        if (removed <= 0) {
            mc.player.sendMessage(Text.literal("Nie masz takich puszek w ekwipunku.").formatted(Formatting.RED), true);
        } else {
            mc.player.sendMessage(Text.literal("Usunięto puszek: " + removed).formatted(Formatting.GREEN), true);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int t = top();

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, t, 0xFFFFFFFF);

        ItemStack preview = selected.createStack(amount);
        int px = cx - 16;
        int py = t + 14;

        context.getMatrices().push();
        context.getMatrices().translate(px, py, 0);
        context.getMatrices().scale(2.0f, 2.0f, 1.0f);
        context.drawItem(preview, 0, 0);
        context.getMatrices().pop();

        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("x" + amount).formatted(Formatting.WHITE), cx + 40, py + 12, 0xFFFFFFFF);

        if (mouseX >= px && mouseX < px + 32 && mouseY >= py && mouseY < py + 32) {
            context.drawItemTooltip(this.textRenderer, preview, mouseX, mouseY);
        }
    }

    /** Suwak 1-64 (co 1). */
    private static class AmountSlider extends SliderWidget {
        private final String prefix;
        private final IntConsumer onChange;

        AmountSlider(int x, int y, int width, int height, String prefix, int amount, IntConsumer onChange) {
            super(x, y, width, height, Text.empty(), (amount - 1) / 63.0);
            this.prefix = prefix;
            this.onChange = onChange;
            updateMessage();
        }

        private int currentAmount() {
            return (int) Math.round(1 + this.value * 63);
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal((prefix == null ? "" : prefix) + currentAmount()));
        }

        @Override
        protected void applyValue() {
            int a = currentAmount();
            this.value = (a - 1) / 63.0; // przyciąganie do pełnych wartości
            if (onChange != null) {
                onChange.accept(a);
            }
        }
    }
}

package pl.easypuszka;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Chroni ghost puszki przed nadpisaniem przez serwer.
 * Przed każdą aktualizacją ekwipunku od serwera robimy zdjęcie ghost itemów,
 * a po niej oddajemy je na miejsce, jeśli serwer wyczyścił slot lub kursor.
 */
public final class GhostKeeper {
    private static final Map<Integer, ItemStack> savedSlots = new HashMap<>();
    private static ItemStack savedCursor = ItemStack.EMPTY;
    private static ScreenHandler savedHandler = null;

    private GhostKeeper() {
    }

    public static boolean isGhost(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Identifier model = stack.get(DataComponentTypes.ITEM_MODEL);
        return model != null && EasyPuszkaClient.MOD_ID.equals(model.getNamespace());
    }

    private static void clear() {
        savedSlots.clear();
        savedCursor = ItemStack.EMPTY;
        savedHandler = null;
    }

    public static void snapshot() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || !mc.isOnThread()) {
            return; // pakiet jest jeszcze na wątku sieciowym, zdjęcie zrobimy na głównym
        }
        clear();
        if (mc.player == null) {
            return;
        }
        ScreenHandler handler = mc.player.currentScreenHandler;
        if (handler == null) {
            return;
        }
        savedHandler = handler;
        for (int i = 0; i < handler.slots.size(); i++) {
            ItemStack s = handler.getSlot(i).getStack();
            if (isGhost(s)) {
                savedSlots.put(i, s.copy());
            }
        }
        ItemStack cursor = handler.getCursorStack();
        if (isGhost(cursor)) {
            savedCursor = cursor.copy();
        }
    }

    public static void restore() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || !mc.isOnThread() || mc.player == null) {
            return;
        }
        ScreenHandler handler = mc.player.currentScreenHandler;
        if (handler == null || handler != savedHandler) {
            clear();
            return;
        }
        for (Map.Entry<Integer, ItemStack> e : savedSlots.entrySet()) {
            int index = e.getKey();
            if (index >= 0 && index < handler.slots.size()) {
                Slot slot = handler.getSlot(index);
                if (slot.getStack().isEmpty()) {
                    slot.setStackNoCallbacks(e.getValue());
                }
            }
        }
        if (!savedCursor.isEmpty() && handler.getCursorStack().isEmpty()) {
            handler.setCursorStack(savedCursor);
        }
        clear();
    }
}

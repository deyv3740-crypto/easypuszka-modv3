package pl.easypuszka;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Picie puszek (ghost Siła II, sumujący się czas) oraz usuwanie puszek z ekwipunku. */
public final class GhostActions {
    private static final int TICKS_PER_CAN = 40;   // 2 sekundy
    private static final int USE_COOLDOWN = 8;     // 0,4 s, żeby przytrzymanie PPM nie zjadło wszystkiego naraz

    private static int ghostTicks = 0;
    private static int lastUseAge = -1000;

    private GhostActions() {
    }

    /** Prawy klik z puszką w ręce. */
    public static ActionResult onUse(PlayerEntity player, World world, Hand hand) {
        if (!world.isClient) {
            return ActionResult.PASS;
        }
        ItemStack stack = player.getStackInHand(hand);
        if (!GhostKeeper.isGhost(stack)) {
            return ActionResult.PASS;
        }
        if (player.age - lastUseAge < USE_COOLDOWN && player.age >= lastUseAge) {
            return ActionResult.SUCCESS;
        }
        lastUseAge = player.age;

        stack.decrement(1);
        if (stack.isEmpty()) {
            player.setStackInHand(hand, ItemStack.EMPTY);
        }

        ghostTicks += TICKS_PER_CAN;
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, ghostTicks, 1, false, false, true));
        return ActionResult.SUCCESS;
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            ghostTicks = 0;
            return;
        }
        if (ghostTicks > 0) {
            ghostTicks--;
            StatusEffectInstance current = mc.player.getStatusEffect(StatusEffects.STRENGTH);
            if (current == null) {
                ghostTicks = 0;
            } else if (ghostTicks == 0 && current.getAmplifier() == 1) {
                mc.player.removeStatusEffect(StatusEffects.STRENGTH);
            }
        }
    }

    /** Usuwa do max puszek danego rodzaju (type == null: obu rodzajów). Zwraca ile usunięto. */
    public static int removeCans(CanType type, int max) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) {
            return 0;
        }
        PlayerInventory inv = mc.player.getInventory();
        int removed = 0;
        for (int i = 0; i < inv.size() && removed < max; i++) {
            ItemStack s = inv.getStack(i);
            if (!GhostKeeper.isGhost(s)) {
                continue;
            }
            if (type != null && CanType.of(s) != type) {
                continue;
            }
            int take = Math.min(s.getCount(), max - removed);
            s.decrement(take);
            removed += take;
            if (s.isEmpty()) {
                inv.setStack(i, ItemStack.EMPTY);
            }
        }
        return removed;
    }
}

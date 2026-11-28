package pl.easypuszka;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Wyrzucone ghost puszki: istnieją tylko na kliencie, mają nazwę nad sobą i można je podnieść. */
public final class GhostDrops {
    private static final int PICKUP_DELAY = 40;   // ticki
    private static final int LIFETIME = 6000;     // 5 minut

    private static final List<Drop> drops = new ArrayList<>();
    private static int nextId = -1_000_000;       // ujemne id, żeby nie kolidowały z encjami serwera

    private static final class Drop {
        final ItemEntity entity;
        int age = 0;

        Drop(ItemEntity entity) {
            this.entity = entity;
        }
    }

    private GhostDrops() {
    }

    /** Wyrzut z ręki (klawisz Q). */
    public static void spawnFromPlayer(PlayerEntity player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemEntity e = new ItemEntity(player.getWorld(), player.getX(), player.getEyeY() - 0.3, player.getZ(), stack.copy());
        Vec3d look = player.getRotationVector();
        e.setVelocity(look.x * 0.3, look.y * 0.3 + 0.1, look.z * 0.3);
        register(e);
    }

    /** Rejestruje encję przedmiotu (także taką, którą stworzył sam Minecraft przy wyrzucie z ekwipunku). */
    public static void register(ItemEntity e) {
        if (!(e.getWorld() instanceof ClientWorld world)) {
            return;
        }
        for (Drop d : drops) {
            if (d.entity == e) {
                return;
            }
        }
        e.setCustomName(e.getStack().getName());
        e.setCustomNameVisible(true);

        boolean alreadyInWorld = world.getEntityById(e.getId()) == e;
        if (!alreadyInWorld) {
            e.setId(nextId--);
            world.addEntity(e);
        }
        drops.add(new Drop(e));
    }

    public static void tick(MinecraftClient mc) {
        Iterator<Drop> it = drops.iterator();
        while (it.hasNext()) {
            Drop d = it.next();
            ItemEntity e = d.entity;
            if (mc.world == null || e.isRemoved() || e.getWorld() != mc.world) {
                it.remove();
                continue;
            }
            d.age++;
            if (d.age > LIFETIME) {
                e.discard();
                it.remove();
                continue;
            }
            if (mc.player != null && !mc.player.isSpectator() && d.age > PICKUP_DELAY
                    && mc.player.getBoundingBox().expand(1.0, 0.5, 1.0).intersects(e.getBoundingBox())) {
                ItemStack copy = e.getStack().copy();
                mc.player.getInventory().insertStack(copy);
                if (copy.isEmpty()) {
                    e.discard();
                    it.remove();
                } else {
                    e.setStack(copy);
                }
            }
        }
    }
}

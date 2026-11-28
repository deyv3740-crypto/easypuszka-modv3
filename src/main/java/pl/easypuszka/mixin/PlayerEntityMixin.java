package pl.easypuszka.mixin;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.easypuszka.GhostDrops;
import pl.easypuszka.GhostKeeper;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {

    /** Wyrzut z ekwipunku (klik poza oknem, Q nad slotem): klient tworzy encję, ale jej nie dodaje do świata. */
    @Inject(method = "dropItem(Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/ItemEntity;",
            at = @At("RETURN"), require = 0)
    private void easypuszka$afterDropItem(ItemStack stack, boolean throwRandomly, boolean retainOwnership,
                                          CallbackInfoReturnable<ItemEntity> cir) {
        ItemEntity entity = cir.getReturnValue();
        if (entity != null && entity.getWorld().isClient && GhostKeeper.isGhost(entity.getStack())) {
            GhostDrops.register(entity);
        }
    }
}

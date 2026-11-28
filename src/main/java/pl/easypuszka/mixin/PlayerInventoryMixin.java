package pl.easypuszka.mixin;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.easypuszka.GhostDrops;
import pl.easypuszka.GhostKeeper;

@Mixin(PlayerInventory.class)
public class PlayerInventoryMixin {

    /** Klawisz Q: klient tylko zabiera przedmiot z ręki, więc sami pokazujemy wyrzuconą ghost puszkę. */
    @Inject(method = "dropSelectedItem", at = @At("RETURN"), require = 0)
    private void easypuszka$afterDropSelected(boolean entireStack, CallbackInfoReturnable<ItemStack> cir) {
        PlayerInventory self = (PlayerInventory) (Object) this;
        ItemStack dropped = cir.getReturnValue();
        if (self.player.getWorld().isClient && GhostKeeper.isGhost(dropped)) {
            GhostDrops.spawnFromPlayer(self.player, dropped);
        }
    }
}

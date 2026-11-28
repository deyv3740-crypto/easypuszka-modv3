package pl.easypuszka.mixin;

import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.easypuszka.GhostKeeper;

@Mixin(Slot.class)
public class SlotMixin {

    /** Ghost puszek nie da się włożyć do craftingu (2x2 w ekwipunku ani 3x3 w stole). */
    @Inject(method = "canInsert", at = @At("HEAD"), cancellable = true, require = 0)
    private void easypuszka$noCrafting(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        Slot self = (Slot) (Object) this;
        if (self.inventory instanceof RecipeInputInventory && GhostKeeper.isGhost(stack)) {
            cir.setReturnValue(false);
        }
    }
}

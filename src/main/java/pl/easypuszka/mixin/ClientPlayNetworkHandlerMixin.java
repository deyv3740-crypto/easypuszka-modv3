package pl.easypuszka.mixin;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SetCursorItemS2CPacket;
import net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.easypuszka.GhostKeeper;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Inject(method = "onInventory", at = @At("HEAD"), require = 0)
    private void easypuszka$inventoryHead(InventoryS2CPacket packet, CallbackInfo ci) {
        GhostKeeper.snapshot();
    }

    @Inject(method = "onInventory", at = @At("RETURN"), require = 0)
    private void easypuszka$inventoryReturn(InventoryS2CPacket packet, CallbackInfo ci) {
        GhostKeeper.restore();
    }

    @Inject(method = "onScreenHandlerSlotUpdate", at = @At("HEAD"), require = 0)
    private void easypuszka$slotHead(ScreenHandlerSlotUpdateS2CPacket packet, CallbackInfo ci) {
        GhostKeeper.snapshot();
    }

    @Inject(method = "onScreenHandlerSlotUpdate", at = @At("RETURN"), require = 0)
    private void easypuszka$slotReturn(ScreenHandlerSlotUpdateS2CPacket packet, CallbackInfo ci) {
        GhostKeeper.restore();
    }

    @Inject(method = "onSetCursorItem", at = @At("HEAD"), require = 0)
    private void easypuszka$cursorHead(SetCursorItemS2CPacket packet, CallbackInfo ci) {
        GhostKeeper.snapshot();
    }

    @Inject(method = "onSetCursorItem", at = @At("RETURN"), require = 0)
    private void easypuszka$cursorReturn(SetCursorItemS2CPacket packet, CallbackInfo ci) {
        GhostKeeper.restore();
    }

    @Inject(method = "onSetPlayerInventory", at = @At("HEAD"), require = 0)
    private void easypuszka$playerInvHead(SetPlayerInventoryS2CPacket packet, CallbackInfo ci) {
        GhostKeeper.snapshot();
    }

    @Inject(method = "onSetPlayerInventory", at = @At("RETURN"), require = 0)
    private void easypuszka$playerInvReturn(SetPlayerInventoryS2CPacket packet, CallbackInfo ci) {
        GhostKeeper.restore();
    }
}

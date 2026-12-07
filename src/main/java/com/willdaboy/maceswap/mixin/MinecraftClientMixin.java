package com.willdaboy.maceswap.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {
    @Unique
    private boolean maceswap$inSequence;

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void maceswap$swapAttack(CallbackInfoReturnable<Boolean> cir) {
        Minecraft client = (Minecraft) (Object) this;

        if (maceswap$inSequence || client.player == null || client.gameMode == null) {
            return;
        }

        Inventory inventory = client.player.getInventory();
        PlayerInventoryAccessor slotAccess = (PlayerInventoryAccessor) inventory;
        int originalSlot = slotAccess.maceswap$getSelectedSlot();

        // Hotbar slots are zero-indexed: axe = slot 4 (index 3), mace = slot 5 (index 4).
        if (originalSlot != 4 || !client.player.getMainHandItem().is(Items.MACE)) {
            return;
        }

        ItemStack axe = inventory.getItem(3);
        if (!axe.is(ItemTags.AXES)) {
            return;
        }

        maceswap$inSequence = true;
        try {
            slotAccess.maceswap$setSelectedSlot(3);
            ((MinecraftClientInvoker) (Object) client).maceswap$invokeStartAttack();

            slotAccess.maceswap$setSelectedSlot(4);
            ((MinecraftClientInvoker) (Object) client).maceswap$invokeStartAttack();
        } finally {
            slotAccess.maceswap$setSelectedSlot(4);
            maceswap$inSequence = false;
        }

        cir.setReturnValue(true);
    }
}

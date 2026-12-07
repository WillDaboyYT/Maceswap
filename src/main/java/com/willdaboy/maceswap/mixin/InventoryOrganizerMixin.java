package com.willdaboy.maceswap.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class InventoryOrganizerMixin {
    @Unique private boolean maceswap$altQWasDown;

    @Inject(method = "tick", at = @At("TAIL"))
    private void maceswap$checkOrganizerHotkey(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        if (client.player == null || client.getWindow() == null) return;

        long window = client.getWindow().getHandle();
        boolean alt = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_ALT) == GLFW.GLFW_PRESS;
        boolean q = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_Q) == GLFW.GLFW_PRESS;
        boolean down = alt && q;

        if (down && !maceswap$altQWasDown && !client.isPaused()) {
            maceswap$organize(client.player.getInventory());
        }
        maceswap$altQWasDown = down;
    }

    @Unique
    private static void maceswap$organize(Inventory inventory) {
        boolean[] locked = new boolean[36];
        locked[5] = true; // Slot 6 stays untouched.
        locked[8] = true; // Slot 9 stays untouched.

        maceswap$place(inventory, locked, 0, stack ->
                stack.is(Items.GOLDEN_APPLE)
                || stack.is(Items.GOLDEN_CARROT)
                || stack.is(Items.COOKED_BEEF));
        maceswap$place(inventory, locked, 1, stack -> stack.is(ItemTags.SWORDS));
        maceswap$place(inventory, locked, 2, stack -> stack.is(ItemTags.PICKAXES));
        maceswap$place(inventory, locked, 3, stack -> stack.is(ItemTags.AXES));
        maceswap$place(inventory, locked, 4, stack -> stack.is(Items.MACE));
        maceswap$place(inventory, locked, 6, stack -> stack.is(Items.WIND_CHARGE));
        maceswap$place(inventory, locked, 7, stack -> stack.is(Items.ENDER_PEARL));
    }

    @Unique
    private static void maceswap$place(Inventory inventory, boolean[] locked, int target,
                                       java.util.function.Predicate<ItemStack> matches) {
        ItemStack current = inventory.getItem(target);
        if (!current.isEmpty() && matches.test(current)) {
            locked[target] = true;
            return;
        }

        for (int source = 0; source < 36; source++) {
            if (source == target || locked[source]) continue;
            ItemStack candidate = inventory.getItem(source);
            if (!candidate.isEmpty() && matches.test(candidate)) {
                inventory.setItem(target, candidate);
                inventory.setItem(source, current);
                locked[target] = true;
                return;
            }
        }
        // If the item is missing, leave this slot alone.
        locked[target] = true;
    }
}

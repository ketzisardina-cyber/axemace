package com.example.axemace;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class AxeMaceClient implements ClientModInitializer {
    private static KeyMapping comboKey;

    @Override
    public void onInitializeClient() {
        comboKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.axemace.combo",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_Q,
                KeyMapping.Category.GAMEPLAY));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (comboKey.consumeClick()) {
                combo(mc);
            }
        });
    }

    private static void combo(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || mc.screen != null) return;

        if (!(mc.hitResult instanceof EntityHitResult hit)) return; // must be aiming at an entity
        Entity target = hit.getEntity();

        Inventory inv = player.getInventory();
        int axeSlot = -1, maceSlot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = inv.getItem(i);
            if (axeSlot < 0 && s.is(ItemTags.AXES)) axeSlot = i;
            if (maceSlot < 0 && s.is(Items.MACE)) maceSlot = i;
        }
        if (axeSlot < 0 || maceSlot < 0) {
            player.displayClientMessage(Component.literal("Need an axe and a mace in your hotbar"), true);
            return;
        }

        int original = inv.getSelectedSlot();

        inv.setSelectedSlot(axeSlot);
        mc.gameMode.attack(player, target);   // syncs the slot change to the server, then attacks
        player.swing(InteractionHand.MAIN_HAND);

        inv.setSelectedSlot(maceSlot);
        mc.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND);

        inv.setSelectedSlot(original);
    }
}

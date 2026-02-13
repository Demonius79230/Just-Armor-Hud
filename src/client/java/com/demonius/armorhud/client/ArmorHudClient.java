package com.demonius.armorhud.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.EquipmentSlot;

public class ArmorHudClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null && !client.player.isSpectator()) {
                renderArmorHud(drawContext, client);
            }
        });
    }

    private void renderArmorHud(DrawContext context, MinecraftClient client) {
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        TextRenderer textRenderer = client.textRenderer;

        // Start position (above hotbar, center-left or just above food/health)
        // Let's place it above the hotbar, slightly to the right of the health bar, or just stack vertically on the left/right of hotbar.
        // A common position is above the hotbar slots.
        // Let's go with a simple vertical list on the bottom right or left.
        // Or horizontal above the hotbar.
        
        int x = width / 2 + 10; // Start slightly to the right of center
        int y = height - 55; // Above the hotbar

        // Iterate armor slots: HEAD, CHEST, LEGS, FEET
        // Or in reverse order usually shown: FEET, LEGS, CHEST, HEAD (bottom up)
        // Or HEAD, CHEST, LEGS, FEET (top down)
        // Let's match standard inventory order: HEAD, CHEST, LEGS, FEET (3, 2, 1, 0)
        
        // Actually, player.getInventory().armor returns a list. Index 0 is feet, 1 legs, 2 chest, 3 head.
        // Let's render from Head (top) to Feet (bottom) or vice versa.
        // Usually, Armor HUDs showing above hotbar grow upwards or sideways.
        
        // Let's draw horizontally above the food bar.
        // Food bar is at right of center.
        // Let's draw above the food bar `y = height - 39 - 10 = height - 49`.
        
        int slotX = width / 2 + 10; // Right of center (where food is)
        int slotY = height - 55;

        // We want to draw 4 items.
        // Let's just draw them in a row above the food bar.
        // Or vertically on the right edge of the screen?
        
        // Let's implement a simple vertical stack on the bottom right for now.
        // X = width - 20
        // Y = height - 20 (moving up)
        
        int itemX = width - 20;
        int itemY = height - 20;

        for (ItemStack stack : client.player.getInventory().armor) {
            if (stack.isEmpty()) continue;

            context.drawItem(stack, itemX, itemY);
            context.drawItemInSlot(textRenderer, stack, itemX, itemY); // Renders count/bar
            
            // Draw durability text
            if (stack.isDamageable()) {
                int maxDamage = stack.getMaxDamage();
                int currentDamage = stack.getDamage();
                int remaining = maxDamage - currentDamage;
                
                // Calculate color based on durability
                int color = 0xFFFFFF;
                if (remaining < maxDamage * 0.1) color = 0xFF0000; // Red
                else if (remaining < maxDamage * 0.5) color = 0xFFFF00; // Yellow
                else color = 0x00FF00; // Green

                String durabilityText = String.valueOf(remaining);
                // Draw text to the left of the item
                context.drawText(textRenderer, durabilityText, itemX - textRenderer.getWidth(durabilityText) - 2, itemY + 4, color, true);
            }
            
            itemY -= 20; // Move up for next item
        }
        
        // Also main hand and offhand?
        // Usually "Armor HUD" implies armor + hands.
        // Let's add Main Hand and Off Hand if present.
        
        ItemStack mainHand = client.player.getMainHandStack();
        ItemStack offHand = client.player.getOffHandStack();
        
        if (!mainHand.isEmpty()) {
             context.drawItem(mainHand, itemX, itemY);
             context.drawItemInSlot(textRenderer, mainHand, itemX, itemY);
             if (mainHand.isDamageable()) {
                 int remaining = mainHand.getMaxDamage() - mainHand.getDamage();
                 String text = String.valueOf(remaining);
                 int color = 0xFFFFFF; // Simplified color logic
                 context.drawText(textRenderer, text, itemX - textRenderer.getWidth(text) - 2, itemY + 4, color, true);
             }
             itemY -= 20;
        }

         if (!offHand.isEmpty()) {
             context.drawItem(offHand, itemX, itemY);
             context.drawItemInSlot(textRenderer, offHand, itemX, itemY);
             if (offHand.isDamageable()) {
                 int remaining = offHand.getMaxDamage() - offHand.getDamage();
                 String text = String.valueOf(remaining);
                 int color = 0xFFFFFF;
                 context.drawText(textRenderer, text, itemX - textRenderer.getWidth(text) - 2, itemY + 4, color, true);
             }
             itemY -= 20;
        }
    }
}

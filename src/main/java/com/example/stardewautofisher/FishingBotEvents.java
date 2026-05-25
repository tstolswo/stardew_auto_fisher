package com.example.stardewautofisher;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StardewAutoFisher.MODID, value = Dist.CLIENT)
@OnlyIn(Dist.CLIENT)
public class FishingBotEvents {

    private static int castTicks = 0;
    private static int retrieveTicks = 0;
    private static int checkHookTicks = 0;

    private static float castYaw = 0f;
    private static float castPitch = 0f;
    private static boolean hasSnapAngles = false;

    static {
        MinecraftForge.EVENT_BUS.register(FishingBotEvents.class);
    }

    @SubscribeEvent
    public static void onLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        // Reset state on disconnect
        castTicks = 0;
        retrieveTicks = 0;
        checkHookTicks = 0;
        hasSnapAngles = false;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (!StardewAutoFisher.enabled) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return;

        // 1. Stardew Fishing Minigame Safety Check
        // If the Stardew Fishing minigame screen is open, yield control immediately and do NOT reel in vanilla-style.
        if (mc.screen != null && mc.screen.getClass().getName().equals("com.bonker.stardewfishing.client.FishingScreen")) {
            // Minigame is currently active. The mixin handles it. Clear bot timers to prevent conflicts.
            castTicks = 0;
            retrieveTicks = 0;
            checkHookTicks = 0;
            return;
        }

        // 2. Scan Hotbar dynamically for a Fishing Rod
        int rodSlot = findFishingRod(player);
        if (rodSlot == -1) {
            // No fishing rod found in the hotbar. Nothing to automate.
            return;
        }

        FishingHook hook = player.fishing;

        if (hook != null) {
            // We have a cast hook active. Reset cast timer and handle bite detection.
            castTicks = 0;

            if (hook.isRemoved()) {
                // Hook was reeled in or destroyed
                return;
            }

            // Detect Bite in Vanilla Mode
            // In official mappings: biting is the boolean field, and getHookedIn() returns the hooked entity (if any).
            boolean isBiting = hook.biting || hook.getHookedIn() != null;

            if (isBiting && retrieveTicks == 0) {
                // Set retrieve delay
                retrieveTicks = Math.max(1, Config.RETRIEVE_DELAY.get());
            }

            if (retrieveTicks > 0) {
                retrieveTicks--;
                if (retrieveTicks == 0) {
                    // Reel in the rod!
                    selectAndUseRod(mc, player, rodSlot);
                    // Schedule recast delay
                    castTicks = Math.max(1, Config.CAST_DELAY.get());
                }
            }

        } else {
            // No active hook (line is reeled in). Reset retrieve ticks.
            retrieveTicks = 0;

            if (castTicks > 0) {
                castTicks--;
                if (castTicks == 0) {
                    // Cast the rod!
                    selectAndUseRod(mc, player, rodSlot);
                    // Schedule hook safety check (to retry cast if it failed to spawn a hook entity)
                    checkHookTicks = 30;
                }
            } else if (checkHookTicks > 0) {
                checkHookTicks--;
                if (checkHookTicks == 0) {
                    // Safety check timer expired and still no hook: retry cast!
                    selectAndUseRod(mc, player, rodSlot);
                    checkHookTicks = 30;
                }
            } else {
                // Initial cast when bot is enabled
                selectAndUseRod(mc, player, rodSlot);
                checkHookTicks = 30;
            }
        }
    }

    private static int findFishingRod(LocalPlayer player) {
        // Scan standard hotbar slots (0 to 8)
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof FishingRodItem) {
                return i;
            }
        }
        return -1;
    }

    private static void selectAndUseRod(Minecraft mc, LocalPlayer player, int slot) {
        // 1. Align/snap player angles if we already have a recorded cast orientation
        if (hasSnapAngles) {
            player.setYRot(castYaw);
            player.setXRot(castPitch);
        } else {
            // Record current orientation as the casting baseline
            castYaw = player.getYRot();
            castPitch = player.getXRot();
            hasSnapAngles = true;
        }

        // 2. Select the hotbar slot containing the fishing rod
        player.getInventory().selected = slot;

        // 3. Right click the mouse to cast/retrieve (exposed via AT)
        mc.startUseItem();
    }
}

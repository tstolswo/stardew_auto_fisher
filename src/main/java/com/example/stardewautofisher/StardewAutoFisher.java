package com.example.stardewautofisher;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod("stardewautofisher")
@OnlyIn(Dist.CLIENT)
public class StardewAutoFisher {

    public static final String MODID = "stardewautofisher";

    // HUD Constants
    public static final String HUD_TEXT = "Auto Fishing is enabled";
    public static final int HUD_COLOR = 0x55FF55; // light green
    public static final int HUD_PADDING = 2;

    // Keys
    public static KeyMapping toggleKey;
    public static KeyMapping hudPositionKey;

    public static volatile boolean enabled = false;

    public StardewAutoFisher() {
        Config.register();
        enabled = Config.ENABLED_BY_DEFAULT.get();
    }

    @Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientEvents {

        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            if (event.getAction() != GLFW.GLFW_PRESS) return;

            int key = event.getKey();

            // Toggle auto-fishing on/off
            if (toggleKey != null && toggleKey.getKey().getValue() == key) {
                enabled = !enabled;
            }

            // Open HUD position editor
            if (hudPositionKey != null && hudPositionKey.getKey().getValue() == key) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.screen == null) {
                    mc.setScreen(new HudPositionScreen());
                }
            }
        }

        @SubscribeEvent
        public static void onRenderHud(RenderGuiOverlayEvent.Post event) {
            if (event.getOverlay() != VanillaGuiOverlay.CHAT_PANEL.type()) return;
            if (!enabled) return;
            if (!Config.HUD_ENABLED.get()) return;

            Minecraft mc = Minecraft.getInstance();
            if (mc.screen != null) return; // Hide HUD notice during screens

            GuiGraphics graphics = event.getGuiGraphics();
            Font font = mc.font;
            int scrWidth = mc.getWindow().getGuiScaledWidth();
            int scrHeight = mc.getWindow().getGuiScaledHeight();

            int textWidth = font.width(HUD_TEXT);
            int textHeight = font.lineHeight;

            int cfgX = Config.HUD_X.get();
            int cfgY = Config.HUD_Y.get();
            int x = cfgX >= 0 ? cfgX : scrWidth - textWidth - HUD_PADDING - 10;
            int y = cfgY >= 0 ? cfgY : scrHeight - textHeight - HUD_PADDING - 10;

            // Background pill
            graphics.fill(
                x - HUD_PADDING,
                y - HUD_PADDING,
                x + textWidth + HUD_PADDING,
                y + textHeight + HUD_PADDING,
                0x88000000
            );

            // Light green text
            graphics.drawString(font, HUD_TEXT, x, y, HUD_COLOR, false);
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModEvents {

        @SubscribeEvent
        public static void registerKeyBindings(RegisterKeyMappingsEvent event) {
            toggleKey = new KeyMapping(
                    "key.stardewautofisher.toggle",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_V, // Default key: V (86)
                    "key.categories.stardewautofisher"
            );

            hudPositionKey = new KeyMapping(
                    "key.stardewautofisher.editHudPosition",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_UNKNOWN,
                    "key.categories.stardewautofisher"
            );

            event.register(toggleKey);
            event.register(hudPositionKey);
        }
    }
}

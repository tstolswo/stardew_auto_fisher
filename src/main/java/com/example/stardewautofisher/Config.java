package com.example.stardewautofisher;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public class Config {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLED_BY_DEFAULT;
    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED;
    public static final ForgeConfigSpec.IntValue HUD_X;
    public static final ForgeConfigSpec.IntValue HUD_Y;

    public static final ForgeConfigSpec.IntValue CAST_DELAY;
    public static final ForgeConfigSpec.IntValue RETRIEVE_DELAY;

    static {
        BUILDER.comment("Stardew Auto Fisher — Client Configuration").push("general");

        ENABLED_BY_DEFAULT = BUILDER
                .comment("Start each game session with Auto Fishing enabled.")
                .define("enabledByDefault", false);

        CAST_DELAY = BUILDER
                .comment("Max ticks delay before casting the fishing rod again.")
                .defineInRange("castDelayTicks", 20, 0, 100);

        RETRIEVE_DELAY = BUILDER
                .comment("Ticks delay before reeling in once a fish bites in vanilla mode.")
                .defineInRange("retrieveDelayTicks", 5, 0, 100);

        BUILDER.pop().push("hud");

        HUD_ENABLED = BUILDER
                .comment("Show the status indicator on-screen when Auto Fishing is enabled.")
                .define("enabled", true);

        HUD_X = BUILDER
                .comment("Horizontal pixel position of the HUD notice.",
                         "Set to -1 to use the default position (bottom-right).",
                         "Tip: use the in-game 'Edit HUD Position' keybinding to drag it instead.")
                .defineInRange("x", -1, -1, 4096);

        HUD_Y = BUILDER
                .comment("Vertical pixel position of the HUD notice.",
                         "Set to -1 to use the default position (bottom-right).",
                         "Tip: use the in-game 'Edit HUD Position' keybinding to drag it instead.")
                .defineInRange("y", -1, -1, 4096);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SPEC, "stardewautofisher-client.toml");
    }
}

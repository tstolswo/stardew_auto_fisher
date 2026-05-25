package com.example.stardewautofisher.mixin;

import com.bonker.stardewfishing.client.FishingMinigame;
import com.example.stardewautofisher.StardewAutoFisher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {FishingMinigame.class}, remap = false)
public class FishingMinigameMixin {
    @Shadow
    private double bobberPos;
    @Shadow
    private double fishPos;
    @Shadow
    private int barSize;
    @Shadow
    private double bobberVelocity;
    @Shadow
    private int maxBobberHeight;
    @Shadow
    private boolean chestVisible;
    @Shadow
    private int chestPos;
    @Shadow
    private float points;

    @Inject(method = "tick(Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;floor(D)I", remap = true))
    private void onTickLogic(boolean mouseDown, CallbackInfo ci) {
        if (StardewAutoFisher.enabled) {
            double targetBobberPos = this.fishPos - (double)this.barSize / 2.0 + 7.0;
            if (this.points / 120.0f > 0.80f && this.chestVisible) {
                targetBobberPos = (double)this.chestPos + 6.5 - (double)this.barSize / 2.0;
            }
            this.bobberPos = targetBobberPos;
            this.bobberVelocity = 0.0;
            if (this.bobberPos > (double)this.maxBobberHeight) {
                this.bobberPos = this.maxBobberHeight;
            } else if (this.bobberPos < 0.0) {
                this.bobberPos = 0.0;
            }
        }
    }
}

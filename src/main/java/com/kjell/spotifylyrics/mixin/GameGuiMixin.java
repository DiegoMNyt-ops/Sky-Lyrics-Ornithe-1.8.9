package com.kjell.spotifylyrics.mixin;

import com.kjell.spotifylyrics.SkyLyricsMod;
import net.minecraft.client.gui.GameGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameGui.class)
public class GameGuiMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void skylyrics$render(float tickDelta, CallbackInfo ci) {
        SkyLyricsMod.renderHud(tickDelta);
    }
}

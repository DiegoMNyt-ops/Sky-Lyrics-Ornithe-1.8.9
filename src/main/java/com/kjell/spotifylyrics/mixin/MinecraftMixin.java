package com.kjell.spotifylyrics.mixin;

import com.kjell.spotifylyrics.SkyLyricsMod;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void skylyrics$tick(CallbackInfo ci) {
        SkyLyricsMod.tick();
    }
}

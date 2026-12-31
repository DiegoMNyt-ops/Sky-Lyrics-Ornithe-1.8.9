package com.kjell.spotifylyrics.mixin;

import com.kjell.spotifylyrics.SkyLyricsMod;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalClientPlayerEntity.class)
public class ChatMixin {
    @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
    private void skylyrics$command(String message, CallbackInfo ci) {
        if (SkyLyricsMod.command(message)) ci.cancel();
    }
}

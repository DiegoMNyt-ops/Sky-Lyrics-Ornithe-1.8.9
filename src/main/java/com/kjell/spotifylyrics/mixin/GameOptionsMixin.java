package com.kjell.spotifylyrics.mixin;

import com.kjell.spotifylyrics.SkyLyricsMod;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameOptions.class)
public class GameOptionsMixin {
    @Shadow @Mutable public KeyBinding[] keyBindings;

    @Inject(method = "load", at = @At("HEAD"))
    private void skylyrics$keys(CallbackInfo ci) {
        keyBindings = SkyLyricsMod.addKeys(keyBindings);
    }
}

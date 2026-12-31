package com.kjell.spotifylyrics;

import com.kjell.spotifylyrics.core.*;
import java.nio.file.Path;
import java.util.Arrays;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.locale.I18n;
import net.minecraft.text.LiteralText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class SkyLyricsMod implements Platform {
    private static final Logger LOGGER = LogManager.getLogger("spotifylyrics");
    private static final KeyBinding CYCLE = key("cycle_mode", 0);
    private static final KeyBinding FONT = key("cycle_font", 0);
    private static final KeyBinding ANIM = key("cycle_animation", 0);
    private static final KeyBinding SETTINGS = key("settings", 24);
    private static final SkyLyricsMod INSTANCE = new SkyLyricsMod();
    private static LyricsCore core;
    private boolean openSettings;

    private static KeyBinding key(String name, int code) {
        return new KeyBinding("key.spotifylyrics." + name, code, "key.category.spotifylyrics.main");
    }

    public static KeyBinding[] addKeys(KeyBinding[] keys) {
        if (Arrays.asList(keys).contains(SETTINGS)) return keys;
        KeyBinding[] all = Arrays.copyOf(keys, keys.length + 4);
        all[keys.length] = CYCLE;
        all[keys.length + 1] = FONT;
        all[keys.length + 2] = ANIM;
        all[keys.length + 3] = SETTINGS;
        return all;
    }

    private static LyricsCore core() {
        if (core == null) {
            Log.use((msg, e) -> LOGGER.info(msg, e), (msg, e) -> LOGGER.warn(msg, e));
            core = new LyricsCore(INSTANCE);
        }
        return core;
    }

    public static void tick() {
        LyricsCore c = core();
        if (INSTANCE.openSettings || SETTINGS.consumeClick()) {
            INSTANCE.openSettings = false;
            Minecraft.getInstance().openScreen(new LyricsSettingsScreen(c, null));
        }
        while (ANIM.consumeClick()) c.cycleAnimation();
        while (CYCLE.consumeClick()) c.cycleMode();
        while (FONT.consumeClick()) c.cycleFont();
    }

    public static void renderHud(float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        Entity camera = mc.getCamera();
        core().renderHud(new LegacyCanvas(), mc.world != null && camera != null ? view(mc, camera, tickDelta) : null);
    }

    /** Returns true if the message was a /lyrics command and must not reach the server. */
    public static boolean command(String message) {
        String[] parts = message.trim().split("\\s+");
        if (!parts[0].equalsIgnoreCase("/lyrics")) return false;
        String feedback = core().command(Arrays.copyOfRange(parts, 1, parts.length));
        Minecraft mc = Minecraft.getInstance();
        if (feedback != null && mc.player != null) mc.player.addMessage(new LiteralText(feedback));
        return true;
    }

    private static PinholeView view(Minecraft mc, Entity e, float pt) {
        double x = e.prevX + (e.x - e.prevX) * pt;
        double y = e.prevY + (e.y - e.prevY) * pt + e.getEyeHeight();
        double z = e.prevZ + (e.z - e.prevZ) * pt;
        float yaw = e.lastYaw + (e.yaw - e.lastYaw) * pt;
        float pitch = e.lastPitch + (e.pitch - e.lastPitch) * pt;
        double fov = mc.options.fov * (mc.player != null ? mc.player.getFovModifier() : 1.0F);
        float daylight = 1.0F - Math.min(1.0F, mc.world.getAmbientDarkness() / 11.0F);
        daylight *= 1.0F - 0.5F * mc.world.getRain(pt);
        return PinholeView.fromAngles(new Vec3d(x, y, z), yaw, pitch, fov, daylight);
    }

    @Override public Path configDir() { return FabricLoader.getInstance().getConfigDir(); }
    @Override public String tr(String key, Object... args) { return I18n.translate("spotifylyrics." + key, args); }
    @Override public String modVersion() {
        return FabricLoader.getInstance().getModContainer("spotifylyrics").get().getMetadata().getVersion().getFriendlyString();
    }
    @Override public boolean customFonts() { return false; }
    @Override public boolean adaptiveColors() { return false; }
    @Override public SkyGrid skyGrid() { return null; }
    @Override public void requestSkySample() { }
    @Override public void openSettings() { openSettings = true; }
    @Override public void overlayMessage(String text) { Minecraft.getInstance().gui.setOverlayMessage(text, false); }
}

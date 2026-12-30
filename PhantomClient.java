package cz.phantom.minigames.client;

import com.mojang.blaze3d.platform.InputConstants;
import cz.phantom.minigames.core.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public final class PhantomClient implements ClientModInitializer {
    static final Lobby LOBBY = new Lobby();
    static Match match;
    static GameType selected = GameType.RED_LIGHT;
    static String notice = "";

    @Override
    public void onInitializeClient() {
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.phantomsminigames.open", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        // Zápas i časovač běží i při zavřeném menu.
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.setScreen(new PhantomScreen());
            if (LOBBY.tick(0.05f)) start();
            if (match != null) match.tick(0.05f);
        });
    }

    static void start() {
        if (LOBBY.size() < 2) {
            notice = "Potřeba aspoň 2 hráči, přidej boty.";
            return;
        }
        LOBBY.close();
        match = new Match(selected, LOBBY.players(), new Random());
        notice = "";
    }
}

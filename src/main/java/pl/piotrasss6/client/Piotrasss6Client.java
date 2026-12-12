package pl.piotrasss6.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.piotrasss6.client.gui.MenuScreen;

public class Piotrasss6Client implements ClientModInitializer {
    public static final String ID = "piotrasss6client";
    public static final Logger LOGGER = LoggerFactory.getLogger("Piotrasss6Client");
    public static KeyBinding MENU;

    @Override
    public void onInitializeClient() {
        Config.load();
        MENU = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.piotrasss6client.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.piotrasss6client"));
        Hud.init();
        Modules.init();
        InventoryLayout.init();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (MENU.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new MenuScreen(null));
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> { Modules.shutdown(); Config.dirty(); Config.save(); });
        // przycisk w menu głównym i menu pauzy
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen || screen instanceof GameMenuScreen)
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Piotrasss6"), b -> client.setScreen(new MenuScreen(screen))).dimensions(4, 4, 80, 16).build());
        });
        LOGGER.info("Piotrasss6 Client załadowany");
    }
}

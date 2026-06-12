package com.bookmymy.client;

import com.bookmymy.client.gui.screens.inventory.ModularBookshelfScreen;
import com.bookmymy.registry.ModMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public final class ModClientEvents {
    private ModClientEvents() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModClientEvents::registerScreens);
    }

    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.MODULAR_BOOKSHELF.get(), ModularBookshelfScreen::new);
    }
}

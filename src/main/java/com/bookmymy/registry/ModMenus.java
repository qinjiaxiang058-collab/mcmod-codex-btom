package com.bookmymy.registry;

import com.bookmymy.BookMyMy;
import com.bookmymy.world.inventory.ModularBookshelfMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.flag.FeatureFlags;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, BookMyMy.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<ModularBookshelfMenu>> MODULAR_BOOKSHELF =
            MENUS.register("modular_bookshelf", () -> new MenuType<>(ModularBookshelfMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenus() {
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}

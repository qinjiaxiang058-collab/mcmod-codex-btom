package com.bookmymy.registry;

import com.bookmymy.BookMyMy;
import com.bookmymy.world.level.block.ModularBookshelfWoodVariant;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BookMyMy.MOD_ID);

    public static final Map<String, DeferredItem<BlockItem>> MODULAR_BOOKSHELVES = registerModularBookshelves();
    public static final DeferredItem<BlockItem> MODULAR_BOOKSHELF = MODULAR_BOOKSHELVES.get("oak");

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static Collection<DeferredItem<BlockItem>> modularBookshelvesInOrder() {
        return MODULAR_BOOKSHELVES.values();
    }

    private static Map<String, DeferredItem<BlockItem>> registerModularBookshelves() {
        Map<String, DeferredItem<BlockItem>> items = new LinkedHashMap<>();
        for (ModularBookshelfWoodVariant variant : ModularBookshelfWoodVariant.VALUES) {
            items.put(variant.id(), ITEMS.registerSimpleBlockItem(
                    variant.blockId(),
                    ModBlocks.MODULAR_BOOKSHELVES.get(variant.id()),
                    new Item.Properties()
            ));
        }
        return Collections.unmodifiableMap(items);
    }
}

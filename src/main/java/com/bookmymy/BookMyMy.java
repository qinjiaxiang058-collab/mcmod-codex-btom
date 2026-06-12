package com.bookmymy;

import com.bookmymy.registry.ModBlockEntities;
import com.bookmymy.registry.ModBlocks;
import com.bookmymy.registry.ModCreativeTabs;
import com.bookmymy.registry.ModItems;
import com.bookmymy.registry.ModMenus;
import com.bookmymy.data.BookMyMyDataGenerators;
import com.bookmymy.client.ModClientEvents;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(BookMyMy.MOD_ID)
public class BookMyMy {
    public static final String MOD_ID = "book_my_my";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BookMyMy(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        BookMyMyDataGenerators.register(modEventBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ModClientEvents.register(modEventBus);
        }
    }
}

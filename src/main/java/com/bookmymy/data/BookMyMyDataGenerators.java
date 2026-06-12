package com.bookmymy.data;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class BookMyMyDataGenerators {
    private BookMyMyDataGenerators() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(BookMyMyDataGenerators::gatherData);
    }

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        generator.addProvider(event.includeClient() || event.includeServer(), new ModularBookshelfDataProvider(output));
    }
}

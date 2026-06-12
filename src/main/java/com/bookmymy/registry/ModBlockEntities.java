package com.bookmymy.registry;

import com.bookmymy.BookMyMy;
import com.bookmymy.world.level.block.entity.ModularBookshelfBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, BookMyMy.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ModularBookshelfBlockEntity>> MODULAR_BOOKSHELF =
            BLOCK_ENTITY_TYPES.register("modular_bookshelf", () -> BlockEntityType.Builder.of(
                    ModularBookshelfBlockEntity::new,
                    ModBlocks.modularBookshelfBlocks()
            ).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}

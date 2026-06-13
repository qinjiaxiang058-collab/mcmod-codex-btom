package com.bookmymy.registry;

import com.bookmymy.BookMyMy;
import com.bookmymy.world.level.block.ModularBookshelfBlock;
import com.bookmymy.world.level.block.ModularBookshelfVariant;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BookMyMy.MOD_ID);

    public static final Map<String, DeferredBlock<ModularBookshelfBlock>> MODULAR_BOOKSHELVES = registerModularBookshelves();
    public static final DeferredBlock<ModularBookshelfBlock> MODULAR_BOOKSHELF = MODULAR_BOOKSHELVES.get("oak");

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    public static Collection<DeferredBlock<ModularBookshelfBlock>> modularBookshelvesInOrder() {
        return MODULAR_BOOKSHELVES.values();
    }

    public static Block[] modularBookshelfBlocks() {
        return MODULAR_BOOKSHELVES.values().stream()
                .map(DeferredBlock::get)
                .toArray(Block[]::new);
    }

    public static boolean isModularBookshelf(Block block) {
        return block instanceof ModularBookshelfBlock;
    }

    private static Map<String, DeferredBlock<ModularBookshelfBlock>> registerModularBookshelves() {
        Map<String, DeferredBlock<ModularBookshelfBlock>> blocks = new LinkedHashMap<>();
        for (ModularBookshelfVariant variant : ModularBookshelfVariant.VALUES) {
            blocks.put(variant.id(), BLOCKS.register(
                    variant.blockId(),
                    () -> new ModularBookshelfBlock(properties(variant))
            ));
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static BlockBehaviour.Properties properties(ModularBookshelfVariant variant) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .mapColor(variant.glassLike() ? MapColor.NONE : MapColor.WOOD)
                .strength(variant.glassLike() ? 0.3F : 1.5F)
                .sound(variant.glassLike() ? SoundType.GLASS : SoundType.WOOD);
        if (variant.glassLike()) {
            properties = properties.noOcclusion();
        }
        return properties;
    }
}

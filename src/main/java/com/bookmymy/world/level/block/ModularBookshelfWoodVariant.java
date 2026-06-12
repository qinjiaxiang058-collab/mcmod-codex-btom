package com.bookmymy.world.level.block;

import java.util.List;

public record ModularBookshelfWoodVariant(
        String id,
        String blockId,
        String woodTexture,
        String planksItem,
        String slabItem,
        String englishWoodName,
        String chineseWoodName
) {
    public static final List<ModularBookshelfWoodVariant> VALUES = List.of(
            new ModularBookshelfWoodVariant("oak", "modular_bookshelf", "minecraft:block/oak_planks", "minecraft:oak_planks", "minecraft:oak_slab", "Oak", "\u6a61\u6728"),
            new ModularBookshelfWoodVariant("spruce", "spruce_modular_bookshelf", "minecraft:block/spruce_planks", "minecraft:spruce_planks", "minecraft:spruce_slab", "Spruce", "\u4e91\u6749\u6728"),
            new ModularBookshelfWoodVariant("birch", "birch_modular_bookshelf", "minecraft:block/birch_planks", "minecraft:birch_planks", "minecraft:birch_slab", "Birch", "\u767d\u6866\u6728"),
            new ModularBookshelfWoodVariant("jungle", "jungle_modular_bookshelf", "minecraft:block/jungle_planks", "minecraft:jungle_planks", "minecraft:jungle_slab", "Jungle", "\u4e1b\u6797\u6728"),
            new ModularBookshelfWoodVariant("acacia", "acacia_modular_bookshelf", "minecraft:block/acacia_planks", "minecraft:acacia_planks", "minecraft:acacia_slab", "Acacia", "\u91d1\u5408\u6b22\u6728"),
            new ModularBookshelfWoodVariant("cherry", "cherry_modular_bookshelf", "minecraft:block/cherry_planks", "minecraft:cherry_planks", "minecraft:cherry_slab", "Cherry", "\u6a31\u82b1\u6728"),
            new ModularBookshelfWoodVariant("dark_oak", "dark_oak_modular_bookshelf", "minecraft:block/dark_oak_planks", "minecraft:dark_oak_planks", "minecraft:dark_oak_slab", "Dark Oak", "\u6df1\u8272\u6a61\u6728"),
            new ModularBookshelfWoodVariant("mangrove", "mangrove_modular_bookshelf", "minecraft:block/mangrove_planks", "minecraft:mangrove_planks", "minecraft:mangrove_slab", "Mangrove", "\u7ea2\u6811\u6728"),
            new ModularBookshelfWoodVariant("bamboo", "bamboo_modular_bookshelf", "minecraft:block/bamboo_planks", "minecraft:bamboo_planks", "minecraft:bamboo_slab", "Bamboo", "\u7af9"),
            new ModularBookshelfWoodVariant("crimson", "crimson_modular_bookshelf", "minecraft:block/crimson_planks", "minecraft:crimson_planks", "minecraft:crimson_slab", "Crimson", "\u7eef\u7ea2"),
            new ModularBookshelfWoodVariant("warped", "warped_modular_bookshelf", "minecraft:block/warped_planks", "minecraft:warped_planks", "minecraft:warped_slab", "Warped", "\u8be1\u5f02")
    );

    public String englishBlockName() {
        return this.englishWoodName + " Modular Bookshelf";
    }

    public String chineseBlockName() {
        return this.chineseWoodName + "\u6a21\u5757\u5316\u4e66\u67b6";
    }
}

package com.bookmymy.world.level.block;

import java.util.List;

public record ModularBookshelfVariant(
        String id,
        String blockId,
        String frameTexture,
        String primaryIngredient,
        String secondaryIngredient,
        String englishMaterialName,
        String chineseMaterialName,
        boolean glassLike,
        String renderType
) {
    public static final List<ModularBookshelfVariant> VALUES = List.of(
            wood("oak", "modular_bookshelf", "minecraft:block/oak_planks", "minecraft:oak_planks", "minecraft:oak_slab", "Oak", "\u6a61\u6728"),
            wood("spruce", "spruce_modular_bookshelf", "minecraft:block/spruce_planks", "minecraft:spruce_planks", "minecraft:spruce_slab", "Spruce", "\u4e91\u6749\u6728"),
            wood("birch", "birch_modular_bookshelf", "minecraft:block/birch_planks", "minecraft:birch_planks", "minecraft:birch_slab", "Birch", "\u767d\u6866\u6728"),
            wood("jungle", "jungle_modular_bookshelf", "minecraft:block/jungle_planks", "minecraft:jungle_planks", "minecraft:jungle_slab", "Jungle", "\u4e1b\u6797\u6728"),
            wood("acacia", "acacia_modular_bookshelf", "minecraft:block/acacia_planks", "minecraft:acacia_planks", "minecraft:acacia_slab", "Acacia", "\u91d1\u5408\u6b22\u6728"),
            wood("cherry", "cherry_modular_bookshelf", "minecraft:block/cherry_planks", "minecraft:cherry_planks", "minecraft:cherry_slab", "Cherry", "\u6a31\u82b1\u6728"),
            wood("dark_oak", "dark_oak_modular_bookshelf", "minecraft:block/dark_oak_planks", "minecraft:dark_oak_planks", "minecraft:dark_oak_slab", "Dark Oak", "\u6df1\u8272\u6a61\u6728"),
            wood("mangrove", "mangrove_modular_bookshelf", "minecraft:block/mangrove_planks", "minecraft:mangrove_planks", "minecraft:mangrove_slab", "Mangrove", "\u7ea2\u6811\u6728"),
            wood("bamboo", "bamboo_modular_bookshelf", "minecraft:block/bamboo_planks", "minecraft:bamboo_planks", "minecraft:bamboo_slab", "Bamboo", "\u7af9"),
            wood("crimson", "crimson_modular_bookshelf", "minecraft:block/crimson_planks", "minecraft:crimson_planks", "minecraft:crimson_slab", "Crimson", "\u7eef\u7ea2"),
            wood("warped", "warped_modular_bookshelf", "minecraft:block/warped_planks", "minecraft:warped_planks", "minecraft:warped_slab", "Warped", "\u8be1\u5f02"),
            glass("glass", "glass_modular_bookshelf", "minecraft:block/glass", "minecraft:glass", "minecraft:glass_pane", "Glass", "\u73bb\u7483"),
            glass("white_stained_glass", "white_stained_glass_modular_bookshelf", "minecraft:block/white_stained_glass", "minecraft:white_stained_glass", "minecraft:white_stained_glass_pane", "White Stained Glass", "\u767d\u8272\u67d3\u8272\u73bb\u7483"),
            glass("light_gray_stained_glass", "light_gray_stained_glass_modular_bookshelf", "minecraft:block/light_gray_stained_glass", "minecraft:light_gray_stained_glass", "minecraft:light_gray_stained_glass_pane", "Light Gray Stained Glass", "\u6de1\u7070\u8272\u67d3\u8272\u73bb\u7483"),
            glass("gray_stained_glass", "gray_stained_glass_modular_bookshelf", "minecraft:block/gray_stained_glass", "minecraft:gray_stained_glass", "minecraft:gray_stained_glass_pane", "Gray Stained Glass", "\u7070\u8272\u67d3\u8272\u73bb\u7483"),
            glass("black_stained_glass", "black_stained_glass_modular_bookshelf", "minecraft:block/black_stained_glass", "minecraft:black_stained_glass", "minecraft:black_stained_glass_pane", "Black Stained Glass", "\u9ed1\u8272\u67d3\u8272\u73bb\u7483"),
            glass("brown_stained_glass", "brown_stained_glass_modular_bookshelf", "minecraft:block/brown_stained_glass", "minecraft:brown_stained_glass", "minecraft:brown_stained_glass_pane", "Brown Stained Glass", "\u68d5\u8272\u67d3\u8272\u73bb\u7483"),
            glass("red_stained_glass", "red_stained_glass_modular_bookshelf", "minecraft:block/red_stained_glass", "minecraft:red_stained_glass", "minecraft:red_stained_glass_pane", "Red Stained Glass", "\u7ea2\u8272\u67d3\u8272\u73bb\u7483"),
            glass("orange_stained_glass", "orange_stained_glass_modular_bookshelf", "minecraft:block/orange_stained_glass", "minecraft:orange_stained_glass", "minecraft:orange_stained_glass_pane", "Orange Stained Glass", "\u6a59\u8272\u67d3\u8272\u73bb\u7483"),
            glass("yellow_stained_glass", "yellow_stained_glass_modular_bookshelf", "minecraft:block/yellow_stained_glass", "minecraft:yellow_stained_glass", "minecraft:yellow_stained_glass_pane", "Yellow Stained Glass", "\u9ec4\u8272\u67d3\u8272\u73bb\u7483"),
            glass("lime_stained_glass", "lime_stained_glass_modular_bookshelf", "minecraft:block/lime_stained_glass", "minecraft:lime_stained_glass", "minecraft:lime_stained_glass_pane", "Lime Stained Glass", "\u9ec4\u7eff\u8272\u67d3\u8272\u73bb\u7483"),
            glass("green_stained_glass", "green_stained_glass_modular_bookshelf", "minecraft:block/green_stained_glass", "minecraft:green_stained_glass", "minecraft:green_stained_glass_pane", "Green Stained Glass", "\u7eff\u8272\u67d3\u8272\u73bb\u7483"),
            glass("cyan_stained_glass", "cyan_stained_glass_modular_bookshelf", "minecraft:block/cyan_stained_glass", "minecraft:cyan_stained_glass", "minecraft:cyan_stained_glass_pane", "Cyan Stained Glass", "\u9752\u8272\u67d3\u8272\u73bb\u7483"),
            glass("light_blue_stained_glass", "light_blue_stained_glass_modular_bookshelf", "minecraft:block/light_blue_stained_glass", "minecraft:light_blue_stained_glass", "minecraft:light_blue_stained_glass_pane", "Light Blue Stained Glass", "\u6de1\u84dd\u8272\u67d3\u8272\u73bb\u7483"),
            glass("blue_stained_glass", "blue_stained_glass_modular_bookshelf", "minecraft:block/blue_stained_glass", "minecraft:blue_stained_glass", "minecraft:blue_stained_glass_pane", "Blue Stained Glass", "\u84dd\u8272\u67d3\u8272\u73bb\u7483"),
            glass("purple_stained_glass", "purple_stained_glass_modular_bookshelf", "minecraft:block/purple_stained_glass", "minecraft:purple_stained_glass", "minecraft:purple_stained_glass_pane", "Purple Stained Glass", "\u7d2b\u8272\u67d3\u8272\u73bb\u7483"),
            glass("magenta_stained_glass", "magenta_stained_glass_modular_bookshelf", "minecraft:block/magenta_stained_glass", "minecraft:magenta_stained_glass", "minecraft:magenta_stained_glass_pane", "Magenta Stained Glass", "\u54c1\u7ea2\u8272\u67d3\u8272\u73bb\u7483"),
            glass("pink_stained_glass", "pink_stained_glass_modular_bookshelf", "minecraft:block/pink_stained_glass", "minecraft:pink_stained_glass", "minecraft:pink_stained_glass_pane", "Pink Stained Glass", "\u7c89\u7ea2\u8272\u67d3\u8272\u73bb\u7483"),
            glass("tinted_glass", "tinted_glass_modular_bookshelf", "minecraft:block/tinted_glass", "minecraft:tinted_glass", "minecraft:tinted_glass", "Tinted Glass", "\u906e\u5149\u73bb\u7483")
    );

    private static ModularBookshelfVariant wood(String id, String blockId, String frameTexture, String primaryIngredient, String secondaryIngredient, String englishMaterialName, String chineseMaterialName) {
        return new ModularBookshelfVariant(id, blockId, frameTexture, primaryIngredient, secondaryIngredient, englishMaterialName, chineseMaterialName, false, null);
    }

    private static ModularBookshelfVariant glass(String id, String blockId, String frameTexture, String primaryIngredient, String secondaryIngredient, String englishMaterialName, String chineseMaterialName) {
        return new ModularBookshelfVariant(id, blockId, frameTexture, primaryIngredient, secondaryIngredient, englishMaterialName, chineseMaterialName, true, "minecraft:translucent");
    }

    public boolean hasRenderType() {
        return this.renderType != null && !this.renderType.isBlank();
    }

    public String englishBlockName() {
        return this.englishMaterialName + " Modular Bookshelf";
    }

    public String chineseBlockName() {
        return this.chineseMaterialName + "\u6a21\u5757\u5316\u4e66\u67b6";
    }
}

package com.bookmymy.data;

import com.bookmymy.BookMyMy;
import com.bookmymy.world.level.block.ModularBookshelfVariant;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModularBookshelfDataProvider implements DataProvider {
    private static final int DECOR_FORWARD_SHIFT = -4;

    private final PackOutput output;

    public ModularBookshelfDataProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        for (ModularBookshelfVariant variant : ModularBookshelfVariant.VALUES) {
            write(futures, cachedOutput, assetPath("blockstates/" + variant.blockId() + ".json"), blockstate(variant));
            write(futures, cachedOutput, assetPath("models/item/" + variant.blockId() + ".json"), itemModel(variant));
            structureModels(variant).forEach((name, model) -> write(futures, cachedOutput, assetPath("models/block/" + variant.id() + "/" + name + ".json"), model));
            decorModels(variant).forEach((name, model) -> write(futures, cachedOutput, assetPath("models/block/" + variant.id() + "/" + name + ".json"), model));
            write(futures, cachedOutput, dataPath("loot_table/blocks/" + variant.blockId() + ".json"), lootTable(variant));
            write(futures, cachedOutput, dataPath("recipe/" + variant.blockId() + ".json"), recipe(variant));
        }

        write(futures, cachedOutput, dataPath("tags/item/bookshelf_storable.json"), bookshelfStorableTag());
        write(futures, cachedOutput, assetPath("lang/en_us.json"), enUsLang());
        write(futures, cachedOutput, assetPath("lang/zh_cn.json"), zhCnLang());
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Book My My modular bookshelf data";
    }

    private void write(List<CompletableFuture<?>> futures, CachedOutput cachedOutput, Path path, JsonElement json) {
        futures.add(DataProvider.saveStable(cachedOutput, json, path));
    }

    private Path assetPath(String relativePath) {
        return this.output.getOutputFolder().resolve("assets").resolve(BookMyMy.MOD_ID).resolve(relativePath);
    }

    private Path dataPath(String relativePath) {
        return this.output.getOutputFolder().resolve("data").resolve(BookMyMy.MOD_ID).resolve(relativePath);
    }

    private static JsonObject blockstate(ModularBookshelfVariant variant) {
        JsonObject root = new JsonObject();
        JsonArray multipart = new JsonArray();
        String[] facings = {"north", "east", "south", "west"};
        String[] baseParts = {
                "bookshelf_back",
                "bookshelf_left_side",
                "bookshelf_right_side",
                "bookshelf_top"
        };

        for (String facing : facings) {
            addHorizontalConnectionCases(multipart, variant, facing, "bookshelf_middle_shelf", false);
            addHorizontalConnectionCases(multipart, variant, facing, "bookshelf_bottom", true);
            for (String part : baseParts) {
                JsonObject when = property("facing", facing);
                if (part.equals("bookshelf_left_side")) {
                    when.addProperty("connect_left", "false");
                } else if (part.equals("bookshelf_right_side")) {
                    when.addProperty("connect_right", "false");
                }
                multipart.add(part(when, apply("block/" + variant.id() + "/" + part, rotationY(facing))));
            }
        }

        for (String facing : facings) {
            int rotation = rotationY(facing);
            for (int visualVariant = 0; visualVariant < 3; visualVariant++) {
                JsonObject emptyWhen = property("facing", facing);
                emptyWhen.addProperty("fill_stage", "0");
                emptyWhen.addProperty("visual_variant", Integer.toString(visualVariant));
                multipart.add(part(emptyWhen, apply("block/" + variantPath(variant, "bookshelf_decor_empty"), rotation)));
            }
            addDecorCases(multipart, variant, facing, rotation, "1", "sparse");
            addDecorCases(multipart, variant, facing, rotation, "2", "half");
            addDecorCases(multipart, variant, facing, rotation, "3", "full");
        }

        root.add("multipart", multipart);
        return root;
    }

    private static void addHorizontalConnectionCases(JsonArray multipart, ModularBookshelfVariant variant, String facing, String modelBaseName, boolean requireNoDownConnection) {
        addHorizontalConnectionCase(multipart, variant, facing, "false", "false", modelBaseName, requireNoDownConnection);
        addHorizontalConnectionCase(multipart, variant, facing, "true", "false", modelBaseName + "_connected_left", requireNoDownConnection);
        addHorizontalConnectionCase(multipart, variant, facing, "false", "true", modelBaseName + "_connected_right", requireNoDownConnection);
        addHorizontalConnectionCase(multipart, variant, facing, "true", "true", modelBaseName + "_connected_left_right", requireNoDownConnection);
    }

    private static void addHorizontalConnectionCase(JsonArray multipart, ModularBookshelfVariant variant, String facing, String connectLeft, String connectRight, String modelName, boolean requireNoDownConnection) {
        JsonObject when = property("facing", facing);
        when.addProperty("connect_left", connectLeft);
        when.addProperty("connect_right", connectRight);
        if (requireNoDownConnection) {
            when.addProperty("connect_down", "false");
        }
        multipart.add(part(when, apply("block/" + variant.id() + "/" + modelName, rotationY(facing))));
    }

    private static void addDecorCases(JsonArray multipart, ModularBookshelfVariant materialVariant, String facing, int rotation, String stage, String stageName) {
        for (int variant = 0; variant < 3; variant++) {
            JsonObject when = property("facing", facing);
            when.addProperty("fill_stage", stage);
            when.addProperty("visual_variant", Integer.toString(variant));
            multipart.add(part(when, apply("block/" + variantPath(materialVariant, "bookshelf_decor_" + stageName + "_" + variant), rotation)));
        }
    }

    private static JsonObject itemModel(ModularBookshelfVariant variant) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", BookMyMy.MOD_ID + ":block/" + variantPath(variant, "modular_bookshelf_empty"));
        return root;
    }

    private static String variantPath(ModularBookshelfVariant variant, String modelName) {
        return variant.id() + "/" + modelName;
    }

    private static java.util.Map<String, JsonObject> structureModels(ModularBookshelfVariant variant) {
        java.util.Map<String, JsonObject> models = new java.util.LinkedHashMap<>();
        models.put("bookshelf_back", frameModel(variant, elements(element(0, 0, 15, 16, 14, 16, "wood"))));
        models.put("bookshelf_middle_shelf", frameModel(variant, elements(element(1, 7, 1, 15, 9, 15, "wood"))));
        models.put("bookshelf_middle_shelf_connected_left", frameModel(variant, elements(element(0, 7, 1, 15, 9, 15, "wood"))));
        models.put("bookshelf_middle_shelf_connected_right", frameModel(variant, elements(element(1, 7, 1, 16, 9, 15, "wood"))));
        models.put("bookshelf_middle_shelf_connected_left_right", frameModel(variant, elements(element(0, 7, 1, 16, 9, 15, "wood"))));
        models.put("bookshelf_left_side", frameModel(variant, elements(element(0, 0, 0, 2, 14, 15, "wood"))));
        models.put("bookshelf_right_side", frameModel(variant, elements(element(14, 0, 0, 16, 14, 15, "wood"))));
        models.put("bookshelf_top", frameModel(variant, elements(element(0, 14, 0, 16, 16, 16, "wood"))));
        models.put("bookshelf_bottom", frameModel(variant, elements(element(2, 0, 0, 14, 2, 15, "wood"))));
        models.put("bookshelf_bottom_connected_left", frameModel(variant, elements(element(0, 0, 0, 14, 2, 15, "wood"))));
        models.put("bookshelf_bottom_connected_right", frameModel(variant, elements(element(2, 0, 0, 16, 2, 15, "wood"))));
        models.put("bookshelf_bottom_connected_left_right", frameModel(variant, elements(element(0, 0, 0, 16, 2, 15, "wood"))));

        JsonArray emptyElements = elements(
                element(0, 0, 15, 16, 14, 16, "wood"),
                element(1, 7, 1, 15, 9, 15, "wood"),
                element(0, 0, 0, 2, 14, 15, "wood"),
                element(14, 0, 0, 16, 14, 15, "wood"),
                element(0, 14, 0, 16, 16, 16, "wood"),
                element(2, 0, 0, 14, 2, 15, "wood")
        );
        models.put("modular_bookshelf_empty", frameModel(variant, emptyElements));
        return models;
    }

    private static java.util.Map<String, JsonObject> decorModels(ModularBookshelfVariant variant) {
        java.util.Map<String, JsonObject> models = new java.util.LinkedHashMap<>();
        models.put("bookshelf_decor_empty", decorModel(variant, elements()));

        for (int visualVariant = 0; visualVariant < 3; visualVariant++) {
            models.put("bookshelf_decor_sparse_" + visualVariant, decorModel(variant, sparseElements(visualVariant)));
            models.put("bookshelf_decor_half_" + visualVariant, decorModel(variant, halfElements(visualVariant)));
            models.put("bookshelf_decor_full_" + visualVariant, decorModel(variant, fullElements(visualVariant)));
        }
        return models;
    }

    private static JsonArray sparseElements(int variant) {
        return switch (variant) {
            case 1 -> elements(
                    book(3, 2, 6, 4, 7, 14),
                    book(5, 2, 6, 6, 6, 14),
                    book(10, 9, 6, 13, 10, 14),
                    map(8, 2, 6, 11, 3, 14)
            );
            case 2 -> elements(
                    book(9, 2, 6, 10, 8, 14),
                    book(11, 2, 6, 12, 7, 14),
                    book(4, 10, 6, 7, 11, 14),
                    map(7, 9, 6, 9, 14, 14)
            );
            default -> elements(
                    book(3, 2, 6, 4, 8, 14),
                    book(5, 2, 6, 6, 7, 14),
                    book(8, 9, 6, 9, 14, 14),
                    map(10, 2, 6, 13, 3, 14)
            );
        };
    }

    private static JsonArray halfElements(int variant) {
        return switch (variant) {
            case 1 -> elements(
                    book(3, 2, 6, 4, 8, 14),
                    book(5, 2, 6, 6, 6, 14),
                    book(7, 2, 6, 8, 8, 14),
                    map(9, 2, 6, 12, 3, 14),
                    book(4, 9, 6, 5, 14, 14),
                    book(6, 9, 6, 7, 13, 14),
                    book(11, 9, 6, 12, 15, 14)
            );
            case 2 -> elements(
                    map(3, 2, 6, 6, 3, 14),
                    book(7, 2, 6, 8, 8, 14),
                    book(9, 2, 6, 10, 7, 14),
                    book(11, 2, 6, 12, 8, 14),
                    book(3, 9, 6, 4, 15, 14),
                    book(5, 9, 6, 6, 13, 14),
                    map(9, 10, 6, 13, 11, 14)
            );
            default -> elements(
                    book(3, 2, 6, 4, 8, 14),
                    book(5, 2, 6, 6, 7, 14),
                    book(7, 2, 6, 8, 8, 14),
                    map(10, 2, 6, 13, 3, 14),
                    book(3, 9, 6, 4, 14, 14),
                    book(5, 9, 6, 6, 15, 14),
                    map(8, 10, 6, 12, 11, 14)
            );
        };
    }

    private static JsonArray fullElements(int variant) {
        return switch (variant) {
            case 1 -> elements(
                    book(2, 2, 6, 3, 8, 14),
                    book(4, 2, 6, 5, 7, 14),
                    book(6, 2, 6, 7, 8, 14),
                    book(8, 2, 6, 9, 6, 14),
                    map(10, 2, 6, 13, 3, 14),
                    book(2, 9, 6, 3, 15, 14),
                    book(4, 9, 6, 5, 14, 14),
                    book(6, 9, 6, 7, 15, 14),
                    book(8, 9, 6, 9, 13, 14),
                    book(11, 9, 6, 12, 15, 14),
                    book(13, 9, 6, 14, 14, 14)
            );
            case 2 -> elements(
                    map(2, 2, 6, 5, 3, 14),
                    book(6, 2, 6, 7, 8, 14),
                    book(8, 2, 6, 9, 7, 14),
                    book(10, 2, 6, 11, 8, 14),
                    book(12, 2, 6, 13, 6, 14),
                    book(2, 9, 6, 3, 14, 14),
                    book(4, 9, 6, 5, 15, 14),
                    map(6, 10, 6, 9, 11, 14),
                    book(10, 9, 6, 11, 15, 14),
                    book(12, 9, 6, 13, 14, 14)
            );
            default -> elements(
                    book(2, 2, 6, 3, 8, 14),
                    book(4, 2, 6, 5, 7, 14),
                    book(6, 2, 6, 7, 8, 14),
                    map(8, 2, 6, 11, 3, 14),
                    book(12, 2, 6, 13, 8, 14),
                    book(2, 9, 6, 3, 15, 14),
                    book(4, 9, 6, 5, 14, 14),
                    book(6, 9, 6, 7, 15, 14),
                    book(8, 9, 6, 9, 13, 14),
                    map(10, 10, 6, 13, 11, 14)
            );
        };
    }

    private static JsonObject bookshelfStorableTag() {
        JsonObject root = new JsonObject();
        root.addProperty("replace", false);
        JsonArray values = new JsonArray();
        values.add("minecraft:book");
        values.add("minecraft:writable_book");
        values.add("minecraft:written_book");
        values.add("minecraft:enchanted_book");
        values.add("minecraft:map");
        values.add("minecraft:filled_map");
        root.add("values", values);
        return root;
    }

    private static JsonObject lootTable(ModularBookshelfVariant variant) {
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:block");
        JsonArray pools = new JsonArray();
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1);
        JsonArray entries = new JsonArray();
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", BookMyMy.MOD_ID + ":" + variant.blockId());
        entries.add(entry);
        pool.add("entries", entries);
        JsonArray conditions = new JsonArray();
        JsonObject condition = new JsonObject();
        condition.addProperty("condition", "minecraft:survives_explosion");
        conditions.add(condition);
        pool.add("conditions", conditions);
        pools.add(pool);
        root.add("pools", pools);
        return root;
    }

    private static JsonObject recipe(ModularBookshelfVariant variant) {
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:crafting_shaped");
        JsonArray pattern = new JsonArray();
        pattern.add("PPP");
        pattern.add("BCB");
        pattern.add("SSS");
        root.add("pattern", pattern);

        JsonObject key = new JsonObject();
        key.add("P", itemIngredient(variant.primaryIngredient()));
        key.add("B", itemIngredient("minecraft:book"));
        key.add("C", itemIngredient("minecraft:chest"));
        key.add("S", itemIngredient(variant.secondaryIngredient()));
        root.add("key", key);

        JsonObject result = new JsonObject();
        result.addProperty("id", BookMyMy.MOD_ID + ":" + variant.blockId());
        result.addProperty("count", 1);
        root.add("result", result);
        return root;
    }

    private static JsonObject enUsLang() {
        JsonObject root = new JsonObject();
        for (ModularBookshelfVariant variant : ModularBookshelfVariant.VALUES) {
            root.addProperty("block.book_my_my." + variant.blockId(), variant.englishBlockName());
        }
        root.addProperty("container.book_my_my.modular_bookshelf", "Modular Bookshelf");
        root.addProperty("itemGroup.book_my_my", "Book My My");
        return root;
    }

    private static JsonObject zhCnLang() {
        JsonObject root = new JsonObject();
        for (ModularBookshelfVariant variant : ModularBookshelfVariant.VALUES) {
            root.addProperty("block.book_my_my." + variant.blockId(), variant.chineseBlockName());
        }
        root.addProperty("container.book_my_my.modular_bookshelf", "\u6a21\u5757\u5316\u4e66\u67b6");
        root.addProperty("itemGroup.book_my_my", "Book My My");
        return root;
    }

    private static JsonObject itemIngredient(String item) {
        JsonObject object = new JsonObject();
        object.addProperty("item", item);
        return object;
    }

    private static JsonObject frameModel(ModularBookshelfVariant variant, JsonArray elements) {
        return model(variant, elements, variant.hasRenderType());
    }

    private static JsonObject decorModel(ModularBookshelfVariant variant, JsonArray elements) {
        return model(variant, elements, false);
    }

    private static JsonObject model(ModularBookshelfVariant variant, JsonArray elements, boolean translucent) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "block/block");
        if (translucent) {
            root.addProperty("render_type", variant.renderType());
        }
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", variant.frameTexture());
        textures.addProperty("wood", variant.frameTexture());
        textures.addProperty("books", "minecraft:block/bookshelf");
        textures.addProperty("map", "minecraft:block/stripped_birch_log");
        root.add("textures", textures);
        root.add("elements", elements);
        return root;
    }

    private static JsonArray elements(JsonObject... elements) {
        JsonArray array = new JsonArray();
        for (JsonObject element : elements) {
            array.add(element);
        }
        return array;
    }

    private static JsonObject book(int fromX, int fromY, int fromZ, int toX, int toY, int toZ) {
        return element(fromX, fromY, shiftDecorZ(fromZ), toX, toY, shiftDecorZ(toZ), "books");
    }

    private static JsonObject map(int fromX, int fromY, int fromZ, int toX, int toY, int toZ) {
        return element(fromX, fromY, shiftDecorZ(fromZ), toX, toY, shiftDecorZ(toZ), "map");
    }

    private static int shiftDecorZ(int z) {
        return Math.max(0, Math.min(16, z + DECOR_FORWARD_SHIFT));
    }

    private static JsonObject element(int fromX, int fromY, int fromZ, int toX, int toY, int toZ, String texture) {
        return elementWithFaces(fromX, fromY, fromZ, toX, toY, toZ, texture, "down", "up", "north", "south", "west", "east");
    }

    private static JsonObject elementWithFaces(int fromX, int fromY, int fromZ, int toX, int toY, int toZ, String texture, String... sides) {
        JsonObject object = new JsonObject();
        JsonArray from = new JsonArray();
        from.add(fromX);
        from.add(fromY);
        from.add(fromZ);
        object.add("from", from);

        JsonArray to = new JsonArray();
        to.add(toX);
        to.add(toY);
        to.add(toZ);
        object.add("to", to);

        JsonObject faces = new JsonObject();
        for (String side : sides) {
            JsonObject face = new JsonObject();
            face.addProperty("texture", "#" + texture);
            faces.add(side, face);
        }
        object.add("faces", faces);
        return object;
    }

    private static JsonObject part(JsonObject when, JsonObject apply) {
        JsonObject part = new JsonObject();
        part.add("when", when);
        part.add("apply", apply);
        return part;
    }

    private static JsonObject property(String name, String value) {
        JsonObject object = new JsonObject();
        object.addProperty(name, value);
        return object;
    }

    private static JsonObject apply(String model, int yRotation) {
        JsonObject apply = new JsonObject();
        apply.addProperty("model", BookMyMy.MOD_ID + ":" + model);
        if (yRotation != 0) {
            apply.addProperty("y", yRotation);
            apply.addProperty("uvlock", true);
        }
        return apply;
    }

    private static int rotationY(String facing) {
        return switch (facing) {
            case "east" -> 90;
            case "south" -> 180;
            case "west" -> 270;
            default -> 0;
        };
    }
}

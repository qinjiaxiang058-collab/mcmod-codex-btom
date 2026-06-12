package com.bookmymy.registry;

import com.bookmymy.BookMyMy;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
    private ModTags() {
    }

    public static final class Items {
        public static final TagKey<Item> BOOKSHELF_STORABLE = TagKey.create(
                Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(BookMyMy.MOD_ID, "bookshelf_storable")
        );

        private Items() {
        }
    }
}

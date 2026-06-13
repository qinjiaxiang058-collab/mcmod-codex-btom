package com.bookmymy.gametest;

import com.bookmymy.BookMyMy;
import com.bookmymy.registry.ModBlocks;
import com.bookmymy.world.inventory.ModularBookshelfMenu;
import com.bookmymy.world.level.block.ModularBookshelfBlock;
import com.bookmymy.world.level.block.entity.ModularBookshelfBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(BookMyMy.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ModularBookshelfGameTests {
    private static final String EMPTY_TEMPLATE = "empty";

    private ModularBookshelfGameTests() {
    }

    @GameTest(template = EMPTY_TEMPLATE, timeoutTicks = 40)
    public static void storageFilterFillStagesAndComparator(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, bookshelfState(Direction.NORTH));
        ModularBookshelfBlockEntity bookshelf = helper.getBlockEntity(pos);

        assertTrue(bookshelf.getItems().isItemValid(0, new ItemStack(Items.BOOK)), "Books must be accepted");
        assertTrue(bookshelf.getItems().isItemValid(0, new ItemStack(Items.FILLED_MAP)), "Filled maps must be accepted");
        assertTrue(!bookshelf.getItems().isItemValid(0, new ItemStack(Items.DIRT)), "Non-book/map items must be rejected");
        assertTrue(bookshelf.getItems().getSlotLimit(0) == 1, "Each bookshelf slot must be limited to one item");
        ItemStack remainder = bookshelf.getItems().insertItem(0, new ItemStack(Items.BOOK, 2), false);
        assertTrue(bookshelf.getItems().getStackInSlot(0).getCount() == 1, "A slot must only accept one inserted book");
        assertTrue(remainder.getCount() == 1, "Extra inserted books must remain outside the slot");
        bookshelf.getItems().setStackInSlot(0, ItemStack.EMPTY);
        helper.assertBlockProperty(pos, ModularBookshelfBlock.FILL_STAGE, 0);
        helper.assertBlockProperty(pos, ModularBookshelfBlock.VISUAL_VARIANT, 0);
        assertTrue(bookshelf.getComparatorSignal() == 0, "Empty shelf comparator signal must be 0");

        bookshelf.getItems().setStackInSlot(0, new ItemStack(Items.BOOK));
        helper.assertBlockProperty(pos, ModularBookshelfBlock.FILL_STAGE, 1);
        int stableVariant = helper.getBlockState(pos).getValue(ModularBookshelfBlock.VISUAL_VARIANT);
        bookshelf.updateAppearance();
        assertTrue(stableVariant == helper.getBlockState(pos).getValue(ModularBookshelfBlock.VISUAL_VARIANT), "Visual variant must be stable");
        assertTrue(bookshelf.getComparatorSignal() == 1, "One occupied slot should produce comparator signal 1");

        for (int slot = 1; slot < 9; slot++) {
            bookshelf.getItems().setStackInSlot(slot, new ItemStack(Items.BOOK));
        }
        helper.assertBlockProperty(pos, ModularBookshelfBlock.FILL_STAGE, 2);

        for (int slot = 9; slot < ModularBookshelfBlockEntity.SLOT_COUNT; slot++) {
            bookshelf.getItems().setStackInSlot(slot, new ItemStack(Items.BOOK));
        }
        helper.assertBlockProperty(pos, ModularBookshelfBlock.FILL_STAGE, 3);
        assertTrue(bookshelf.getComparatorSignal() == 15, "Full shelf comparator signal must be 15");

        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE, timeoutTicks = 40)
    public static void connectsOnlyMatchingFacingShelves(GameTestHelper helper) {
        BlockPos center = new BlockPos(2, 2, 2);
        BlockState northShelf = bookshelfState(Direction.NORTH);
        helper.setBlock(center, northShelf);
        helper.setBlock(center.west(), northShelf);
        helper.setBlock(center.east(), northShelf);
        helper.setBlock(center.above(), northShelf);
        helper.setBlock(center.below(), northShelf);
        helper.setBlock(center.north(), bookshelfState(Direction.EAST));

        helper.assertBlockProperty(center, ModularBookshelfBlock.CONNECT_LEFT, true);
        helper.assertBlockProperty(center, ModularBookshelfBlock.CONNECT_RIGHT, true);
        helper.assertBlockProperty(center, ModularBookshelfBlock.CONNECT_UP, true);
        helper.assertBlockProperty(center, ModularBookshelfBlock.CONNECT_DOWN, true);
        helper.assertBlockProperty(center.north(), ModularBookshelfBlock.CONNECT_RIGHT, false);

        BlockPos mixedCenter = new BlockPos(1, 1, 4);
        helper.setBlock(mixedCenter, bookshelfState("white_stained_glass", Direction.NORTH));
        helper.setBlock(mixedCenter.east(), northShelf);
        helper.assertBlockProperty(mixedCenter, ModularBookshelfBlock.CONNECT_RIGHT, false);
        helper.assertBlockProperty(mixedCenter.east(), ModularBookshelfBlock.CONNECT_LEFT, false);

        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE, timeoutTicks = 40)
    public static void quickMoveRespectsBookshelfStorageTag(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, bookshelfState("glass", Direction.NORTH));
        ModularBookshelfBlockEntity bookshelf = helper.getBlockEntity(pos);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.getInventory().clearContent();

        ModularBookshelfMenu menu = new ModularBookshelfMenu(
                0,
                player.getInventory(),
                bookshelf.getItems(),
                ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(pos))
        );

        player.getInventory().setItem(9, new ItemStack(Items.DIRT));
        menu.quickMoveStack(player, 27);
        assertTrue(bookshelf.getItems().getStackInSlot(0).isEmpty(), "Invalid shift-click items must not enter the shelf");
        assertTrue(player.getInventory().contains(new ItemStack(Items.DIRT)), "Invalid shift-click items should remain in player inventory");

        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.BOOK, 2));
        menu.quickMoveStack(player, 27);
        assertTrue(isSingleBook(bookshelf.getItems().getStackInSlot(0)), "Shift-clicked books should fill the first shelf slot one at a time");
        assertTrue(isSingleBook(bookshelf.getItems().getStackInSlot(1)), "Shift-clicked books should continue into the next shelf slot");
        assertTrue(player.getInventory().getItem(9).isEmpty(), "Source player slot should be emptied after moving two books");

        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE, timeoutTicks = 40)
    public static void dropsStoredItemsWhenDestroyed(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, bookshelfState(Direction.NORTH));
        ModularBookshelfBlockEntity bookshelf = helper.getBlockEntity(pos);
        bookshelf.getItems().setStackInSlot(0, new ItemStack(Items.BOOK));
        bookshelf.getItems().setStackInSlot(1, new ItemStack(Items.FILLED_MAP));

        helper.destroyBlock(pos);
        helper.runAfterDelay(2, () -> {
            helper.assertItemEntityPresent(Items.BOOK, pos, 2.0D);
            helper.assertItemEntityPresent(Items.FILLED_MAP, pos, 2.0D);
            helper.succeed();
        });
    }

    private static BlockState bookshelfState(Direction facing) {
        return bookshelfState("oak", facing);
    }

    private static BlockState bookshelfState(String variantId, Direction facing) {
        return ModBlocks.MODULAR_BOOKSHELVES.get(variantId).get()
                .defaultBlockState()
                .setValue(ModularBookshelfBlock.FACING, facing);
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(message);
        }
    }

    private static boolean isSingleBook(ItemStack stack) {
        return stack.is(Items.BOOK) && stack.getCount() == 1;
    }
}

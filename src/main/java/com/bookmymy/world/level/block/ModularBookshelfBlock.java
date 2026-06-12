package com.bookmymy.world.level.block;

import com.bookmymy.world.level.block.entity.ModularBookshelfBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class ModularBookshelfBlock extends BaseEntityBlock {
    public static final MapCodec<ModularBookshelfBlock> CODEC = simpleCodec(ModularBookshelfBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty FILL_STAGE = IntegerProperty.create("fill_stage", 0, 3);
    public static final IntegerProperty VISUAL_VARIANT = IntegerProperty.create("visual_variant", 0, 2);
    public static final BooleanProperty CONNECT_LEFT = BooleanProperty.create("connect_left");
    public static final BooleanProperty CONNECT_RIGHT = BooleanProperty.create("connect_right");
    public static final BooleanProperty CONNECT_UP = BooleanProperty.create("connect_up");
    public static final BooleanProperty CONNECT_DOWN = BooleanProperty.create("connect_down");

    public ModularBookshelfBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(FILL_STAGE, 0)
                .setValue(VISUAL_VARIANT, 0)
                .setValue(CONNECT_LEFT, false)
                .setValue(CONNECT_RIGHT, false)
                .setValue(CONNECT_UP, false)
                .setValue(CONNECT_DOWN, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FILL_STAGE, VISUAL_VARIANT, CONNECT_LEFT, CONNECT_RIGHT, CONNECT_UP, CONNECT_DOWN);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(FILL_STAGE, 0)
                .setValue(VISUAL_VARIANT, 0);
        return updateConnections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return updateConnections(state, level, pos);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ModularBookshelfBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return null;
    }

    @Nullable
    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity instanceof ModularBookshelfBlockEntity bookshelf ? bookshelf : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            MenuProvider menuProvider = state.getMenuProvider(level, pos);
            if (menuProvider != null) {
                serverPlayer.openMenu(menuProvider);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof ModularBookshelfBlockEntity bookshelf) {
                bookshelf.dropContents(level, pos);
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ModularBookshelfBlockEntity bookshelf) {
            return bookshelf.getComparatorSignal();
        }
        return 0;
    }

    private static BlockState updateConnections(BlockState state, LevelAccessor level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return state
                .setValue(CONNECT_LEFT, connectsTo(level, pos.relative(facing.getCounterClockWise()), state.getBlock(), facing))
                .setValue(CONNECT_RIGHT, connectsTo(level, pos.relative(facing.getClockWise()), state.getBlock(), facing))
                .setValue(CONNECT_UP, connectsTo(level, pos.above(), state.getBlock(), facing))
                .setValue(CONNECT_DOWN, connectsTo(level, pos.below(), state.getBlock(), facing));
    }

    private static boolean connectsTo(BlockGetter level, BlockPos pos, Block block, Direction facing) {
        BlockState neighbor = level.getBlockState(pos);
        return neighbor.is(block) && neighbor.getValue(FACING) == facing;
    }
}

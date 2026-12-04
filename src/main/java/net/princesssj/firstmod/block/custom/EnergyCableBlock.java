package net.princesssj.firstmod.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.princesssj.firstmod.block.entity.ModBlockEntities;
import net.princesssj.firstmod.block.entity.custom.EnergyCableBlockEntity;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public class EnergyCableBlock extends BaseEntityBlock implements IWrenchable {
    public static final MapCodec<EnergyCableBlock> CODEC = simpleCodec(EnergyCableBlock::new);

    public static final EnumProperty<ConnectionMode> NORTH = EnumProperty.create("north", ConnectionMode.class);
    public static final EnumProperty<ConnectionMode> EAST = EnumProperty.create("east", ConnectionMode.class);
    public static final EnumProperty<ConnectionMode> SOUTH = EnumProperty.create("south", ConnectionMode.class);
    public static final EnumProperty<ConnectionMode> WEST = EnumProperty.create("west", ConnectionMode.class);
    public static final EnumProperty<ConnectionMode> UP = EnumProperty.create("up", ConnectionMode.class);
    public static final EnumProperty<ConnectionMode> DOWN = EnumProperty.create("down", ConnectionMode.class);

    public static final Map<Direction, EnumProperty<ConnectionMode>> PROPERTY_BY_DIRECTION = Map.of(
            Direction.NORTH, NORTH,
            Direction.EAST, EAST,
            Direction.SOUTH, SOUTH,
            Direction.WEST, WEST,
            Direction.UP, UP,
            Direction.DOWN, DOWN
    );

    private static final VoxelShape CORE_SHAPE = Block.box(5, 5, 5, 11, 11, 11);
    private static final Map<Direction, VoxelShape> ARM_SHAPES = Map.of(
            Direction.NORTH, Block.box(5, 5, 0, 11, 11, 5),
            Direction.SOUTH, Block.box(5, 5, 11, 11, 11, 16),
            Direction.WEST, Block.box(0, 5, 5, 5, 11, 11),
            Direction.EAST, Block.box(11, 5, 5, 16, 11, 11),
            Direction.DOWN, Block.box(5, 0, 5, 11, 5, 11),
            Direction.UP, Block.box(5, 11, 5, 11, 16, 11)
    );

    public EnergyCableBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, ConnectionMode.NONE)
                .setValue(EAST, ConnectionMode.NONE)
                .setValue(SOUTH, ConnectionMode.NONE)
                .setValue(WEST, ConnectionMode.NONE)
                .setValue(UP, ConnectionMode.NONE)
                .setValue(DOWN, ConnectionMode.NONE));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CORE_SHAPE;
        for (Direction dir : Direction.values()) {
            if (state.getValue(PROPERTY_BY_DIRECTION.get(dir)).isConnected()) {
                shape = Shapes.or(shape, ARM_SHAPES.get(dir));
            }
        }
        return shape;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = this.defaultBlockState();
        for (Direction dir : Direction.values()) {
            boolean connected = canConnectTo(level, pos, dir, ConnectionMode.NORMAL);
            state = state.setValue(PROPERTY_BY_DIRECTION.get(dir), connected ? ConnectionMode.NORMAL : ConnectionMode.NONE);
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (level instanceof Level realLevel) {
            ConnectionMode configuredMode = realLevel.getBlockEntity(pos) instanceof EnergyCableBlockEntity cable
                    ? cable.getSideMode(direction)
                    : state.getValue(PROPERTY_BY_DIRECTION.get(direction));

            boolean connected = canConnectTo(realLevel, pos, direction, configuredMode);
            return state.setValue(PROPERTY_BY_DIRECTION.get(direction), connected ? configuredMode : ConnectionMode.NONE);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    private boolean canConnectTo(Level level, BlockPos cablePos, Direction dir, ConnectionMode selfMode) {
        if (!selfMode.isConnected()) {
            return false;
        }
        BlockPos neighborPos = cablePos.relative(dir);
        if (level.getBlockEntity(neighborPos) instanceof EnergyCableBlockEntity neighborCable
                && !neighborCable.getSideMode(dir.getOpposite()).isConnected()) {
            return false;
        }
        if (level.getBlockState(neighborPos).getBlock() instanceof EnergyCableBlock) {
            return true;
        }
        return level.getCapability(Capabilities.Energy.BLOCK, neighborPos, dir.getOpposite()) != null;
    }

    @Override
    public @Nullable ConnectionMode cycleSideMode(Level level, BlockPos pos, BlockState state, Direction side) {
        if (!(level.getBlockEntity(pos) instanceof EnergyCableBlockEntity cable)) {
            return null;
        }
        ConnectionMode next = cable.cycleSideMode(side);
        boolean connected = canConnectTo(level, pos, side, next);

        BlockState updatedState = state.setValue(PROPERTY_BY_DIRECTION.get(side), connected ? next : ConnectionMode.NONE);
        level.setBlockAndUpdate(pos, updatedState);
        level.invalidateCapabilities(pos);

        BlockPos neighborPos = pos.relative(side);
        level.neighborChanged(neighborPos, this, null);
        if (level.getBlockState(neighborPos).getBlock() instanceof EnergyCableBlock neighborBlock) {
            BlockState neighborState = level.getBlockState(neighborPos);
            ConnectionMode neighborMode = level.getBlockEntity(neighborPos) instanceof EnergyCableBlockEntity nc
                    ? nc.getSideMode(side.getOpposite())
                    : neighborState.getValue(PROPERTY_BY_DIRECTION.get(side.getOpposite()));
            boolean neighborConnected = neighborBlock.canConnectTo(level, neighborPos, side.getOpposite(), neighborMode);
            level.setBlockAndUpdate(neighborPos,
                    neighborState.setValue(PROPERTY_BY_DIRECTION.get(side.getOpposite()), neighborConnected ? neighborMode : ConnectionMode.NONE));
        }

        return next;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyCableBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.ENERGY_CABLE_BE.get(),
                (lvl, pos, st, be) -> be.tick(lvl, pos, st));
    }
}

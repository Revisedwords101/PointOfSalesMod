package com.reverentworlds.revsposmod.block;

import com.mojang.serialization.MapCodec;
import com.reverentworlds.revsposmod.entity.VendingMachineBlockEntity;
import com.reverentworlds.revsposmod.screen.VendingMachineScreenHandlerCustomer;
import com.reverentworlds.revsposmod.screen.VendingMachineScreenHandlerOwner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import static com.reverentworlds.revsposmod.client.IronXylophoneSFX.playIronXylophone;

public class VendingMachineBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final MapCodec<VendingMachineBlock> CODEC = simpleCodec(VendingMachineBlock::new);

    // Slightly inset so Minecraft never treats it as a full light-blocking cube
    private static final VoxelShape LOWER_SHAPE = Block.box(0.1, 0.0, 0.1, 15.9, 16.0, 15.9);
    private static final VoxelShape UPPER_SHAPE = Block.box(0.1, 0.0, 0.1, 15.9, 18.0, 15.9);


    public VendingMachineBlock(Properties properties) {
        super(Properties.of()
                .mapColor(MapColor.STONE)
                .strength(3.0f)
                .lightLevel(state -> 7));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? UPPER_SHAPE : LOWER_SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new VendingMachineBlockEntity(pos, state) : null;
    }

    //FINALLY got the vending machine to face the player when placed
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        // Checks that there is room above for the upper half and faces the player
        if (pos.getY() < level.getMaxBuildHeight() - 1 && level.getBlockState(pos.above()).canBeReplaced(context)) {
            return this.defaultBlockState()
                    .setValue(FACING, context.getHorizontalDirection().getOpposite())
                    .setValue(HALF, DoubleBlockHalf.LOWER);
        }
        return null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
        if (!level.isClientSide && placer instanceof Player player) {
            BlockPos bottomPos = state.hasProperty(HALF) && state.getValue(HALF) == DoubleBlockHalf.UPPER
                    ? pos.below()
                    : pos;

            if (level.getBlockEntity(bottomPos) instanceof VendingMachineBlockEntity be) {
                be.setOwner(player.getUUID());
            }
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState belowState = level.getBlockState(pos.below());
        return belowState.isSolid() || belowState.getBlock() instanceof BaseEntityBlock;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            DoubleBlockHalf half = state.getValue(HALF);
            BlockPos otherPos = (half == DoubleBlockHalf.LOWER) ? pos.above() : pos.below();
            BlockState otherState = level.getBlockState(otherPos);
            if (otherState.is(this) && otherState.getValue(HALF) != half) {
                level.destroyBlock(otherPos, false);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockPos bottomPos = state.hasProperty(HALF) && state.getValue(HALF) == DoubleBlockHalf.UPPER
                ? pos.below()
                : pos;

        if (level.getBlockEntity(bottomPos) instanceof VendingMachineBlockEntity be) {
            //If vending machine has no owner, next person to click on it gets ownership.
            if (be.getOwner() == null) {
                be.setOwner(player.getUUID());
                playIronXylophone(be);
                player.displayClientMessage(Component.literal("You now own this vending machine!"), true);
                return InteractionResult.CONSUME;
            }
            //SHift click releases player ownership
            if (be.isOwner(player) && player.isSecondaryUseActive()) {
                be.setOwner(null);
                playIronXylophone(be);
                player.displayClientMessage(Component.literal("You released ownership of this vending machine."), true);
                return InteractionResult.CONSUME;
            }
            //Ownership restocking and earning management.
            if (be.isOwner(player)) {
                // Owner interaction (e.g., open stocking/admin menu)
                player.openMenu(new SimpleMenuProvider(
                        (containerId, playerInventory, p) ->
                                new VendingMachineScreenHandlerOwner(
                                        containerId, playerInventory, be.vendingInventory, ContainerLevelAccess.create(level, bottomPos)),
                        Component.translatable("container.revsposmod.vending_machine.owner")
                ), bottomPos);
            } else {
                player.openMenu(new SimpleMenuProvider(
                        (containerId, playerInventory, p) ->
                                new VendingMachineScreenHandlerCustomer(containerId, playerInventory, be.vendingInventory, ContainerLevelAccess.create(level, bottomPos)),
                        Component.translatable("container.revsposmod.vending_machine.customer")
                ), bottomPos);
            }
        }

        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            // drops inventory from the lower half where the BlockEntity lives and also itself :3
            if (!state.hasProperty(HALF) || state.getValue(HALF) == DoubleBlockHalf.LOWER) {
                if (level.getBlockEntity(pos) instanceof VendingMachineBlockEntity be) {
                    be.drops();
                    if (!level.isClientSide) {
                        popResource(level, pos, new ItemStack(this.asItem()));
                    }
                    level.updateNeighbourForOutputSignal(pos, this);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }
}
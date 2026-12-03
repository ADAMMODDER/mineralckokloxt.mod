package com.mineralkokloxt;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.nbt.CompoundTag;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Mineral furnace: right-click with minerals to load it (max 30).
 * Once 25-30 are loaded (random target per batch) it cooks for 5 seconds and
 * drops one explosive ball of that mineral.
 */
public class MineralFurnace extends BaseEntityBlock {
    public MineralFurnace(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FurnaceEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, ModBlockEntities.FURNACE.get(), (lvl, pos, st, be) -> be.tick());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof FurnaceEntity furnace)) return InteractionResult.PASS;

        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof ModItems.MineralItem mineralItem) {
            int added = furnace.insert(mineralItem.mineral, held.getCount());
            if (added == 0) {
                player.displayClientMessage(Component.literal("Furnace full or holds a different mineral"), true);
                return InteractionResult.FAIL;
            }
            if (!player.getAbilities().instabuild) {
                held.shrink(added);
            }
            player.displayClientMessage(Component.literal(furnace.status()), true);
            return InteractionResult.SUCCESS;
        }

        player.displayClientMessage(Component.literal(furnace.status()), true);
        return InteractionResult.SUCCESS;
    }

    // ---------- Block entity ----------

    public static class FurnaceEntity extends BlockEntity {
        private static final int MIN_BATCH = 25;
        private static final int MAX_BATCH = 30;
        private static final int COOK_TICKS = 100;

        private Mineral mineral;
        private int count;
        private int target;
        private int progress;

        public FurnaceEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.FURNACE.get(), pos, state);
        }

        public int insert(Mineral m, int available) {
            if (mineral != null && mineral != m) return 0;
            int added = Math.min(MAX_BATCH - count, available);
            if (added <= 0) return 0;
            if (mineral == null) {
                mineral = m;
                target = ThreadLocalRandom.current().nextInt(MIN_BATCH, MAX_BATCH + 1);
            }
            count += added;
            setChanged();
            return added;
        }

        public void tick() {
            if (mineral == null || count < target) {
                progress = 0;
                return;
            }
            if (++progress < COOK_TICKS) return;

            Block.popResource(level, worldPosition.above(),
                    new ItemStack(ModItems.BALL.get(mineral).get()));
            mineral = null;
            count = 0;
            target = 0;
            progress = 0;
            setChanged();
        }

        public String status() {
            if (mineral == null) return "Furnace empty";
            return mineral.displayName() + ": " + count + " loaded, batch target " + target;
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.putInt("Count", count);
            tag.putInt("Target", target);
            tag.putInt("Progress", progress);
            if (mineral != null) tag.putString("Mineral", mineral.id);
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            count = tag.getInt("Count");
            target = tag.getInt("Target");
            progress = tag.getInt("Progress");
            mineral = Mineral.byId(tag.getString("Mineral"));
        }
    }
}

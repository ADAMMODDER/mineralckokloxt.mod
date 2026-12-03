package com.mineralkokloxt;

import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Mineral furnace: right-click with minerals to load it (max 30).
 * Once 25-30 are loaded (random target per batch) it cooks for 5 seconds and
 * drops one explosive ball of that mineral.
 */
public class MineralFurnace extends BlockWithEntity {
    public static final Block BLOCK = new MineralFurnace(
            FabricBlockSettings.create().strength(3.5F).sounds(BlockSoundGroup.STONE));
    public static BlockEntityType<FurnaceEntity> ENTITY_TYPE;

    public MineralFurnace(AbstractBlock.Settings settings) {
        super(settings);
    }

    public static void register() {
        Identifier id = MineralkokloxtMod.id("mineral_furnace");
        Registry.register(Registries.ITEM, id, new BlockItem(BLOCK, new Item.Settings()));
        Registry.register(Registries.BLOCK, id, BLOCK);
        ENTITY_TYPE = Registry.register(Registries.BLOCK_ENTITY_TYPE, id,
                BlockEntityType.Builder.create(FurnaceEntity::new, BLOCK).build(null));
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FurnaceEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient ? null : checkType(type, ENTITY_TYPE, (w, p, s, be) -> be.tick());
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        if (!(world.getBlockEntity(pos) instanceof FurnaceEntity furnace)) return ActionResult.PASS;

        ItemStack held = player.getStackInHand(hand);
        if (held.getItem() instanceof ModItems.MineralItem mineralItem) {
            int added = furnace.insert(mineralItem.mineral, held.getCount());
            if (added == 0) {
                player.sendMessage(Text.literal("Furnace full or holds a different mineral"), true);
                return ActionResult.FAIL;
            }
            if (!player.getAbilities().creativeMode) {
                held.decrement(added);
            }
            player.sendMessage(Text.literal(furnace.status()), true);
            return ActionResult.SUCCESS;
        }

        player.sendMessage(Text.literal(furnace.status()), true);
        return ActionResult.SUCCESS;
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
            super(ENTITY_TYPE, pos, state);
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
            markDirty();
            return added;
        }

        public void tick() {
            if (mineral == null || count < target) {
                progress = 0;
                return;
            }
            if (++progress < COOK_TICKS) return;

            Block.dropStack(world, pos.up(), new ItemStack(ModItems.BALL.get(mineral)));
            mineral = null;
            count = 0;
            target = 0;
            progress = 0;
            markDirty();
        }

        public String status() {
            if (mineral == null) return "Furnace empty";
            return mineral.displayName() + ": " + count + " loaded, batch target " + target;
        }

        @Override
        public void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            nbt.putInt("Count", count);
            nbt.putInt("Target", target);
            nbt.putInt("Progress", progress);
            if (mineral != null) nbt.putString("Mineral", mineral.id);
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            count = nbt.getInt("Count");
            target = nbt.getInt("Target");
            progress = nbt.getInt("Progress");
            mineral = Mineral.byId(nbt.getString("Mineral"));
        }
    }
}

package com.mineralkokloxt;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Summon a mineral helper: place 8 storage blocks of the same mineral in a 3x3 ring,
 * then right-click the empty center with a Redstone Block in hand.
 * The helper is a player-created Iron Golem (friendly guard) with the mineral's name.
 */
public final class HelperSummon {
    private HelperSummon() {}

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            ItemStack held = player.getStackInHand(hand);
            if (world.isClient || held.getItem() != Items.REDSTONE_BLOCK) return ActionResult.PASS;

            BlockPos center = hit.getBlockPos().offset(hit.getSide());
            if (!world.getBlockState(center).isAir()) return ActionResult.PASS;

            Mineral mineral = findRing(world, center);
            if (mineral == null) return ActionResult.PASS;

            var helper = EntityType.IRON_GOLEM.create(world);
            if (helper == null) return ActionResult.PASS;

            helper.refreshPositionAndAngles(center.getX() + 0.5, center.getY(), center.getZ() + 0.5, 0.0F, 0.0F);
            helper.setPlayerCreated(true);
            helper.setCustomName(Text.literal(mineral.displayName() + " Helper"));
            helper.setCustomNameVisible(true);
            world.spawnEntity(helper);

            if (!player.getAbilities().creativeMode) {
                held.decrement(1);
            }
            return ActionResult.SUCCESS;
        });
    }

    private static Mineral findRing(World world, BlockPos center) {
        for (Mineral m : Mineral.values()) {
            Block storage = ModBlocks.STORAGE.get(m);
            boolean complete = true;
            for (BlockPos p : BlockPos.iterate(center.add(-1, 0, -1), center.add(1, 0, 1))) {
                if (p.equals(center)) continue;
                if (!world.getBlockState(p).isOf(storage)) {
                    complete = false;
                    break;
                }
            }
            if (complete) return m;
        }
        return null;
    }
}

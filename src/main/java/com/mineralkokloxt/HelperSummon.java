package com.mineralkokloxt;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Summon a mineral helper: place 8 storage blocks of the same mineral in a 3x3 ring,
 * then right-click the empty center with a Redstone Block in hand.
 * The helper is a player-created Iron Golem (friendly guard) with the mineral's name.
 */
public final class HelperSummon {

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide || event.getHand() != InteractionHand.MAIN_HAND) return;

        ItemStack held = event.getItemStack();
        if (!held.is(Items.REDSTONE_BLOCK)) return;
        if (event.getFace() == null) return;

        Player player = event.getEntity();
        BlockPos center = event.getPos().relative(event.getFace());
        if (!level.getBlockState(center).isAir()) return;

        Mineral mineral = findRing(level, center);
        if (mineral == null) return;

        IronGolem helper = EntityType.IRON_GOLEM.create(level);
        if (helper == null) return;

        helper.moveTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5, 0.0F, 0.0F);
        helper.setPlayerCreated(true);
        helper.setCustomName(Component.literal(mineral.displayName() + " Helper"));
        helper.setCustomNameVisible(true);
        level.addFreshEntity(helper);

        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        event.setCanceled(true);
    }

    private static Mineral findRing(Level level, BlockPos center) {
        for (Mineral m : Mineral.values()) {
            Block storage = ModBlocks.STORAGE.get(m).get();
            boolean complete = true;
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
                if (p.equals(center)) continue;
                BlockState state = level.getBlockState(p);
                if (!state.is(storage)) {
                    complete = false;
                    break;
                }
            }
            if (complete) return m;
        }
        return null;
    }
}

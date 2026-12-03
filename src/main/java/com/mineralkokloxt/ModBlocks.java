package com.mineralkokloxt;

import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ModBlocks {
    public static final Map<Mineral, Block> ORE = new EnumMap<>(Mineral.class);
    public static final Map<Mineral, Block> STORAGE = new EnumMap<>(Mineral.class);
    public static final Map<Mineral, Block> POLISHED = new EnumMap<>(Mineral.class);

    private ModBlocks() {}

    public static void register() {
        for (Mineral m : Mineral.values()) {
            // Ore drops the mineral crystal instead of itself
            ORE.put(m, register(m.id + "_ore", new DropBlock(settings(3.0F), () -> ModItems.CRYSTAL.get(m))));
            // Storage and decorative blocks drop themselves
            STORAGE.put(m, register(m.id + "_block", new DropBlock(settings(5.0F), null)));
            POLISHED.put(m, register("polished_" + m.id, new DropBlock(settings(5.0F), null)));
        }
    }

    private static AbstractBlock.Settings settings(float hardness) {
        return FabricBlockSettings.create().strength(hardness).sounds(BlockSoundGroup.STONE);
    }

    private static Block register(String name, Block block) {
        Identifier id = MineralkokloxtMod.id(name);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, id, block);
    }

    /** Block that drops a chosen item (or itself when drop is null) without needing a loot table file. */
    public static class DropBlock extends Block {
        private final Supplier<Item> drop;

        public DropBlock(AbstractBlock.Settings settings, Supplier<Item> drop) {
            super(settings);
            this.drop = drop;
        }

        @Override
        public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
            Item item = drop == null ? this.asItem() : drop.get();
            return List.of(new ItemStack(item));
        }
    }
}

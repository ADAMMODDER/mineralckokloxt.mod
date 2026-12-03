package com.mineralkokloxt;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MineralkokloxtMod.MOD_ID);

    public static final Map<Mineral, RegistryObject<Block>> ORE = new EnumMap<>(Mineral.class);
    public static final Map<Mineral, RegistryObject<Block>> STORAGE = new EnumMap<>(Mineral.class);
    public static final Map<Mineral, RegistryObject<Block>> POLISHED = new EnumMap<>(Mineral.class);

    public static final RegistryObject<Block> FURNACE = BLOCKS.register("mineral_furnace",
            () -> new MineralFurnace(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.STONE)));

    static {
        for (Mineral m : Mineral.values()) {
            // Ore drops the mineral crystal instead of itself
            ORE.put(m, BLOCKS.register(m.id + "_ore",
                    () -> new DropBlock(props(3.0F), () -> ModItems.CRYSTAL.get(m).get())));
            // Storage and decorative blocks drop themselves
            STORAGE.put(m, BLOCKS.register(m.id + "_block",
                    () -> new DropBlock(props(5.0F), null)));
            POLISHED.put(m, BLOCKS.register("polished_" + m.id,
                    () -> new DropBlock(props(5.0F), null)));
        }
    }

    private ModBlocks() {}

    private static BlockBehaviour.Properties props(float hardness) {
        return BlockBehaviour.Properties.of().strength(hardness).sound(SoundType.STONE);
    }

    /** Block that drops a chosen item (or itself when drop is null) without needing a loot table file. */
    public static class DropBlock extends Block {
        private final Supplier<Item> drop;

        public DropBlock(BlockBehaviour.Properties properties, Supplier<Item> drop) {
            super(properties);
            this.drop = drop;
        }

        @Override
        public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
            Item item = drop == null ? this.asItem() : drop.get();
            return List.of(new ItemStack(item));
        }
    }
}

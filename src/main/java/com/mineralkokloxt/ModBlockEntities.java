package com.mineralkokloxt;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MineralkokloxtMod.MOD_ID);

    public static final RegistryObject<BlockEntityType<MineralFurnace.FurnaceEntity>> FURNACE =
            BLOCK_ENTITIES.register("mineral_furnace",
                    () -> BlockEntityType.Builder.of(MineralFurnace.FurnaceEntity::new, ModBlocks.FURNACE.get())
                            .build(null));

    private ModBlockEntities() {}
}

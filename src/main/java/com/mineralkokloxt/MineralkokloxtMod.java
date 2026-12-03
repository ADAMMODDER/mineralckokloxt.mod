package com.mineralkokloxt;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MineralkokloxtMod.MOD_ID)
public class MineralkokloxtMod {
    public static final String MOD_ID = "mineralkokloxt";

    public MineralkokloxtMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModItems.CREATIVE_TABS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);

        // Right-click events (helper summon) run on the Forge event bus
        MinecraftForge.EVENT_BUS.register(new HelperSummon());
    }
}

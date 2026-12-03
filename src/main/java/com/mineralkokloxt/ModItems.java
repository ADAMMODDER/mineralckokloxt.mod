package com.mineralkokloxt;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.crafting.Ingredient;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MineralkokloxtMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MineralkokloxtMod.MOD_ID);

    public static final Map<Mineral, RegistryObject<Item>> CRYSTAL = new EnumMap<>(Mineral.class);
    public static final Map<Mineral, RegistryObject<Item>> BALL = new EnumMap<>(Mineral.class);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB = CREATIVE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("Mineralkokloxt"))
                    .icon(() -> new ItemStack(CRYSTAL.get(Mineral.KOKLOXITE).get()))
                    .displayItems((params, output) -> ITEMS.getEntries().forEach(e -> output.accept(e.get())))
                    .build());

    static {
        for (Mineral m : Mineral.values()) {
            RegistryObject<Item> crystal = ITEMS.register(m.id + "_crystal",
                    () -> new MineralItem(m, new Item.Properties()));
            CRYSTAL.put(m, crystal);
            BALL.put(m, ITEMS.register(m.id + "_bomb",
                    () -> new ExplosiveBallItem(m, new Item.Properties().stacksTo(16))));

            Tier tier = new MineralTier(m, crystal);
            ArmorMaterial armor = new MineralArmorMaterial(m, crystal);

            ITEMS.register(m.id + "_pickaxe", () -> new PickaxeItem(tier, 1, -2.8F, new Item.Properties()));
            ITEMS.register(m.id + "_sword", () -> new SwordItem(tier, 3, -2.4F, new Item.Properties()));
            ITEMS.register(m.id + "_axe", () -> new AxeItem(tier, 6.0F, -3.1F, new Item.Properties()));
            ITEMS.register(m.id + "_shovel", () -> new ShovelItem(tier, 1.5F, -3.0F, new Item.Properties()));
            ITEMS.register(m.id + "_hoe", () -> new HoeItem(tier, 0, -1.0F, new Item.Properties()));

            ITEMS.register(m.id + "_helmet", () -> new ArmorItem(armor, ArmorItem.Type.HELMET, new Item.Properties()));
            ITEMS.register(m.id + "_chestplate", () -> new ArmorItem(armor, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
            ITEMS.register(m.id + "_leggings", () -> new ArmorItem(armor, ArmorItem.Type.LEGGINGS, new Item.Properties()));
            ITEMS.register(m.id + "_boots", () -> new ArmorItem(armor, ArmorItem.Type.BOOTS, new Item.Properties()));

            // Block items for the ores, storage and polished blocks
            ITEMS.register(m.id + "_ore", () -> new BlockItem(ModBlocks.ORE.get(m).get(), new Item.Properties()));
            ITEMS.register(m.id + "_block", () -> new BlockItem(ModBlocks.STORAGE.get(m).get(), new Item.Properties()));
            ITEMS.register("polished_" + m.id, () -> new BlockItem(ModBlocks.POLISHED.get(m).get(), new Item.Properties()));
        }

        ITEMS.register("mineral_furnace", () -> new BlockItem(ModBlocks.FURNACE.get(), new Item.Properties()));
    }

    private ModItems() {}

    // ---------- Item classes ----------

    /** Raw mineral crystal (used in the furnace and as repair material). */
    public static class MineralItem extends Item {
        public final Mineral mineral;

        public MineralItem(Mineral mineral, Item.Properties properties) {
            super(properties);
            this.mineral = mineral;
        }
    }

    /**
     * Explosive ball. Right-click to explode at the point you aim at (up to 40 blocks away).
     * Power scales with the mineral's durability.
     */
    public static class ExplosiveBallItem extends Item {
        private static final double RANGE = 40.0;
        public final Mineral mineral;

        public ExplosiveBallItem(Mineral mineral, Item.Properties properties) {
            super(properties);
            this.mineral = mineral;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide) {
                HitResult hit = player.pick(RANGE, 1.0F, false);
                Vec3 target = hit.getLocation();
                level.explode(player, target.x, target.y, target.z,
                        mineral.explosionPower(), Level.ExplosionInteraction.TNT);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                player.getCooldowns().addCooldown(this, 20);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    // ---------- Materials ----------

    public record MineralTier(Mineral mineral, RegistryObject<Item> repair) implements Tier {
        @Override
        public int getUses() { return mineral.durability; }

        @Override
        public float getSpeed() { return mineral.miningSpeed; }

        @Override
        public float getAttackDamageBonus() { return mineral.attackDamage; }

        @Override
        public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
            // Same harvest limits as the vanilla tier with the same mining level
            return switch (mineral.miningLevel) {
                case 2 -> Tiers.IRON.getIncorrectBlocksForDrops();
                case 3 -> Tiers.DIAMOND.getIncorrectBlocksForDrops();
                default -> Tiers.NETHERITE.getIncorrectBlocksForDrops();
            };
        }

        @Override
        public int getEnchantmentValue() { return mineral.enchantability; }

        @Override
        public Ingredient getRepairIngredient() { return Ingredient.of(repair.get()); }
    }

    public record MineralArmorMaterial(Mineral mineral, RegistryObject<Item> repair) implements ArmorMaterial {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return (int) (mineral.durability * durabilityFactor(type));
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return protectionBase(type) + mineral.miningLevel - 2;
        }

        @Override
        public int getEnchantmentValue() { return mineral.enchantability; }

        @Override
        public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_DIAMOND; }

        @Override
        public Ingredient getRepairIngredient() { return Ingredient.of(repair.get()); }

        @Override
        public String getName() { return MineralkokloxtMod.MOD_ID + ":" + mineral.id; }

        @Override
        public float getToughness() { return 1.0F + mineral.miningLevel * 0.5F; }

        @Override
        public float getKnockbackResistance() { return 0.0F; }

        private static float durabilityFactor(ArmorItem.Type type) {
            return switch (type) {
                case HELMET -> 0.35F;
                case CHESTPLATE -> 0.5F;
                case LEGGINGS -> 0.45F;
                default -> 0.3F;
            };
        }

        private static int protectionBase(ArmorItem.Type type) {
            return switch (type) {
                case HELMET -> 2;
                case CHESTPLATE -> 5;
                case LEGGINGS -> 4;
                default -> 2;
            };
        }
    }
}

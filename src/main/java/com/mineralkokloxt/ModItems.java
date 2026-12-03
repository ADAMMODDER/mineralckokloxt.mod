package com.mineralkokloxt;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.AxeItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.util.TypedActionResult;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    public static final Map<Mineral, Item> CRYSTAL = new EnumMap<>(Mineral.class);
    public static final Map<Mineral, Item> BALL = new EnumMap<>(Mineral.class);

    private ModItems() {}

    public static void register() {
        for (Mineral m : Mineral.values()) {
            Item crystal = reg(m.id + "_crystal", new MineralItem(m, new Item.Settings()));
            CRYSTAL.put(m, crystal);
            BALL.put(m, reg(m.id + "_bomb", new ExplosiveBallItem(m, new Item.Settings().maxCount(16))));

            ToolMaterial tool = new MineralToolMaterial(m, crystal);
            ArmorMaterial armor = new MineralArmorMaterial(m, crystal);

            reg(m.id + "_pickaxe", new PickaxeItem(tool, 1, -2.8F, new Item.Settings()));
            reg(m.id + "_sword", new SwordItem(tool, 3, -2.4F, new Item.Settings()));
            reg(m.id + "_axe", new AxeItem(tool, 6.0F, -3.1F, new Item.Settings()));
            reg(m.id + "_shovel", new ShovelItem(tool, 1.5F, -3.0F, new Item.Settings()));
            reg(m.id + "_hoe", new HoeItem(tool, 0, -1.0F, new Item.Settings()));

            reg(m.id + "_helmet", new ArmorItem(armor, ArmorItem.Type.HELMET, new Item.Settings()));
            reg(m.id + "_chestplate", new ArmorItem(armor, ArmorItem.Type.CHESTPLATE, new Item.Settings()));
            reg(m.id + "_leggings", new ArmorItem(armor, ArmorItem.Type.LEGGINGS, new Item.Settings()));
            reg(m.id + "_boots", new ArmorItem(armor, ArmorItem.Type.BOOTS, new Item.Settings()));
        }

        registerCreativeTab();
    }

    private static <T extends Item> T reg(String name, T item) {
        return Registry.register(Registries.ITEM, MineralkokloxtMod.id(name), item);
    }

    private static void registerCreativeTab() {
        ItemGroup group = FabricItemGroup.builder()
                .displayName(Text.literal("Mineralkokloxt"))
                .icon(() -> new ItemStack(CRYSTAL.get(Mineral.KOKLOXITE)))
                .entries((context, entries) -> Registries.ITEM.forEach(item -> {
                    if (MineralkokloxtMod.MOD_ID.equals(Registries.ITEM.getId(item).getNamespace())) {
                        entries.add(item);
                    }
                }))
                .build();
        Registry.register(Registries.ITEM_GROUP, MineralkokloxtMod.id("main"), group);
    }

    // ---------- Item classes ----------

    /** Raw mineral crystal (used in the furnace and as repair material). */
    public static class MineralItem extends Item {
        public final Mineral mineral;

        public MineralItem(Mineral mineral, Item.Settings settings) {
            super(settings);
            this.mineral = mineral;
        }
    }

    /**
     * Explosive ball. Right-click to throw it at the point you aim at (up to 40 blocks away).
     * Power scales with the mineral's durability.
     */
    public static class ExplosiveBallItem extends Item {
        private static final double RANGE = 40.0;
        public final Mineral mineral;

        public ExplosiveBallItem(Mineral mineral, Item.Settings settings) {
            super(settings);
            this.mineral = mineral;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient) {
                Vec3d target = user.raycast(RANGE, 1.0F, false).getPos();
                world.createExplosion(user, target.x, target.y, target.z,
                        mineral.explosionPower(), World.ExplosionSourceType.TNT);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
                user.getItemCooldownManager().set(this, 20);
            }
            return TypedActionResult.success(stack, world.isClient);
        }
    }

    // ---------- Materials ----------

    public record MineralToolMaterial(Mineral mineral, Item repair) implements ToolMaterial {
        @Override
        public int getDurability() { return mineral.durability; }

        @Override
        public float getMiningSpeedMultiplier() { return mineral.miningSpeed; }

        @Override
        public float getAttackDamage() { return mineral.attackDamage; }

        @Override
        public int getMiningLevel() { return mineral.miningLevel; }

        @Override
        public int getEnchantability() { return mineral.enchantability; }

        @Override
        public Ingredient getRepairIngredient() { return Ingredient.ofItems(repair); }
    }

    public record MineralArmorMaterial(Mineral mineral, Item repair) implements ArmorMaterial {
        @Override
        public int getDurability(ArmorItem.Type slot) {
            return (int) (mineral.durability * durabilityFactor(slot));
        }

        @Override
        public int getProtection(ArmorItem.Type slot) {
            return protectionBase(slot) + mineral.miningLevel - 2;
        }

        @Override
        public int getEnchantability() { return mineral.enchantability; }

        @Override
        public SoundEvent getEquipSound() { return SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND; }

        @Override
        public Ingredient getRepairIngredient() { return Ingredient.ofItems(repair); }

        @Override
        public String getName() { return MineralkokloxtMod.MOD_ID + ":" + mineral.id; }

        @Override
        public float getToughness() { return 1.0F + mineral.miningLevel * 0.5F; }

        @Override
        public float getKnockbackResistance() { return 0.0F; }

        private static float durabilityFactor(ArmorItem.Type slot) {
            return switch (slot) {
                case HELMET -> 0.35F;
                case CHESTPLATE -> 0.5F;
                case LEGGINGS -> 0.45F;
                default -> 0.3F;
            };
        }

        private static int protectionBase(ArmorItem.Type slot) {
            return switch (slot) {
                case HELMET -> 2;
                case CHESTPLATE -> 5;
                case LEGGINGS -> 4;
                default -> 2;
            };
        }
    }
}

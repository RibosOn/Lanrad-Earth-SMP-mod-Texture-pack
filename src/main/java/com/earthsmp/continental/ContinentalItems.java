package com.earthsmp.continental;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.ArrayList;
import java.util.List;

public final class ContinentalItems {
	public static final String TAG_ID = "continental_id";

	public static final String DEATH_SCYTHE = "death_scythe";
	public static final String SUN_STAFF = "sun_staff";
	public static final String ICE_HAMMER = "ice_hammer";
	public static final String DESERT_SPEAR = "desert_spear";
	public static final String POSEIDONS_WRATH = "poseidons_wrath";
	public static final String JUNGLE_SWORD = "jungle_sword";
	public static final String DOUBLE_DAGGER = "double_dagger";

	public static final String CONTINENTAL_CROWN = "continental_crown";
	public static final String CONTINENTAL_CAPE = "continental_cape";
	public static final String CONTINENTAL_LEGGINGS = "continental_leggings";
	public static final String CONTINENTAL_BOOTS = "continental_boots";
	public static final String CONTINENTAL_WINGS = "continental_wings";

	public static final List<String> ALL_IDS = List.of(
		DEATH_SCYTHE,
		SUN_STAFF,
		ICE_HAMMER,
		DESERT_SPEAR,
		POSEIDONS_WRATH,
		JUNGLE_SWORD,
		DOUBLE_DAGGER,
		CONTINENTAL_CROWN,
		CONTINENTAL_CAPE,
		CONTINENTAL_LEGGINGS,
		CONTINENTAL_BOOTS,
		CONTINENTAL_WINGS
	);

	// Base diamond sword speed is 1.6 attacks/sec (player base = 4.0, so modifier = speed - 4.0).
	// Base netherite sword damage is 8 (player base = 1.0, so modifier = +7.0).
	private static final double BASE_SWORD_MOD_DAMAGE = 7.0;
	private static final double BASE_SWORD_SPEED = 1.6;
	private static final double PLAYER_BASE_SPEED = 4.0;

	private static final Identifier RANGE_MOD_ID = ContinentalMod.id("weapon_range");
	private static final Identifier ARMOR_MOD_ID = ContinentalMod.id("armor_value");
	private static final Identifier TOUGH_MOD_ID = ContinentalMod.id("armor_toughness");
	private static final Identifier KB_MOD_ID = ContinentalMod.id("armor_kb_resist");

	private ContinentalItems() {}

	public static String getId(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return "";
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return "";
		}
		return data.copyTag().getStringOr(TAG_ID, "");
	}

	public static boolean isHeld(LivingEntity entity, String id) {
		return id.equals(getId(entity.getMainHandItem())) || id.equals(getId(entity.getOffhandItem()));
	}

	public static boolean isArmorEquipped(LivingEntity entity, EquipmentSlot slot, String id) {
		return id.equals(getId(entity.getItemBySlot(slot)));
	}

	public static ItemStack create(String id, MinecraftServer server) {
		return switch (id) {
			case DEATH_SCYTHE -> makeDeathScythe();
			case SUN_STAFF -> makeSunStaff();
			case ICE_HAMMER -> makeIceHammer();
			case DESERT_SPEAR -> makeDesertSpear();
			case POSEIDONS_WRATH -> makePoseidonsWrath(server);
			case JUNGLE_SWORD -> makeJungleSword();
			case DOUBLE_DAGGER -> makeDoubleDagger();
			case CONTINENTAL_CROWN -> makeArmor(Items.GOLDEN_HELMET, CONTINENTAL_CROWN, "Continental Crown",
				ChatFormatting.GOLD, 4500, EquipmentSlotGroup.HEAD, 3.0,
				"Fire Resistance (while worn)", "Netherite Armor | +2 Knockback Resistance");
			case CONTINENTAL_CAPE -> makeArmor(Items.NETHERITE_CHESTPLATE, CONTINENTAL_CAPE, "Continental Cape",
				ChatFormatting.DARK_PURPLE, 5000, EquipmentSlotGroup.CHEST, 8.0,
				"Resistance I (while worn)", "Netherite Armor | +2 Knockback Resistance");
			case CONTINENTAL_LEGGINGS -> makeArmor(Items.NETHERITE_LEGGINGS, CONTINENTAL_LEGGINGS, "Continental Leggings",
				ChatFormatting.AQUA, 5000, EquipmentSlotGroup.LEGS, 6.0,
				"Speed II (while worn)", "Netherite Armor | +2 Knockback Resistance");
			case CONTINENTAL_BOOTS -> makeArmor(Items.LEATHER_BOOTS, CONTINENTAL_BOOTS, "Continental Boots",
				ChatFormatting.LIGHT_PURPLE, 4500, EquipmentSlotGroup.FEET, 3.0,
				"Regeneration II (while worn)", "Netherite Armor | +2 Knockback Resistance");
			case CONTINENTAL_WINGS -> makeContinentalWings();
			default -> ItemStack.EMPTY;
		};
	}

	private static void tagItem(ItemStack stack, String id, String name, ChatFormatting color, int maxDamage, String... loreLines) {
		CompoundTag tag = new CompoundTag();
		tag.putString(TAG_ID, id);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(id), List.of()));
		stack.set(DataComponents.MAX_DAMAGE, maxDamage);
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(name).withStyle(style -> style.withColor(color).withItalic(false).withBold(true)));
		List<Component> lore = new ArrayList<>();
		for (String line : loreLines) {
			lore.add(Component.literal(line).withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)));
		}
		stack.set(DataComponents.LORE, new ItemLore(lore));
	}

	private static ItemAttributeModifiers weaponMods(double damageMod, double speedMod, double rangeMod) {
		ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
			.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damageMod, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
			.add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, speedMod, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
		if (rangeMod != 0.0) {
			builder.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(RANGE_MOD_ID, rangeMod, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
		}
		return builder.build();
	}

	private static ItemStack makeDeathScythe() {
		ItemStack stack = new ItemStack(Items.NETHERITE_SWORD);
		double speed = BASE_SWORD_SPEED * 0.65; // -35% speed of diamond sword = 1.04
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, weaponMods(BASE_SWORD_MOD_DAMAGE + 3.0, speed - PLAYER_BASE_SPEED, 3.0));
		tagItem(stack, DEATH_SCYTHE, "Death Scythe", ChatFormatting.DARK_RED, 5000,
			"Europe Weapon",
			"Slow Speed (-35%) | +3 Range | +3 Damage",
			"5% Bleeding (0.5❤ / 5s for 1m)",
			"25% Lifesteal (100% of damage dealt)",
			"Passive (Hand): Strength I");
		return stack;
	}

	private static ItemStack makeSunStaff() {
		ItemStack stack = new ItemStack(Items.IRON_SPEAR);
		double speed = BASE_SWORD_SPEED * 1.5; // +50% speed of diamond sword = 2.4
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, weaponMods(BASE_SWORD_MOD_DAMAGE + 2.0, speed - PLAYER_BASE_SPEED, 1.0));
		stack.remove(DataComponents.KINETIC_WEAPON);
		stack.remove(DataComponents.PIERCING_WEAPON);
		tagItem(stack, SUN_STAFF, "Sun Staff", ChatFormatting.GOLD, 5000,
			"Asia Weapon",
			"Fast Speed (+50%) | +1 Range | +2 Damage",
			"10% Sun Burn (burns even in water, 1m)",
			"50% Full Heal on Enchanted Golden Apple",
			"Right-Click: Lunge 15 blocks (10s CD)",
			"Passive (Hand): Resistance II");
		return stack;
	}

	private static ItemStack makeIceHammer() {
		ItemStack stack = new ItemStack(Items.MACE);
		double maceSpeed = 0.6;
		// Base mace damage modifier is +5.0; uncharged +3 / full +5 bonuses are applied dynamically in MaceItemMixin
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, weaponMods(5.0, maceSpeed - PLAYER_BASE_SPEED, 0.0));
		tagItem(stack, ICE_HAMMER, "Ice Hammer", ChatFormatting.AQUA, 6000,
			"Antarctica Weapon",
			"Mace Speed | +5 Full / +3 Uncharged Damage",
			"5% Freezing (instant + 1m) | 5% Root (10s)",
			"Special: +10% dmg per block above base jump",
			"Passive (Hand): +125% speed on snow & ice | 2x fall dmg");
		return stack;
	}

	private static ItemStack makeDesertSpear() {
		ItemStack stack = new ItemStack(Items.DIAMOND_SPEAR);
		double speed = BASE_SWORD_SPEED * 1.5;
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, weaponMods(BASE_SWORD_MOD_DAMAGE + 2.0, speed - PLAYER_BASE_SPEED, 1.0));
		stack.remove(DataComponents.KINETIC_WEAPON);
		stack.remove(DataComponents.PIERCING_WEAPON);
		tagItem(stack, DESERT_SPEAR, "Desert Spear", ChatFormatting.YELLOW, 5000,
			"Africa Weapon",
			"Fast Speed (+50%) | +1 Range | +2 Damage",
			"5% Hunger III (1m) | 5% Fling 7 blocks up | 25% Lifesteal",
			"Right-Click: Phase through walls 3s (15s CD)",
			"Passive (Hand): +125% speed on sand & soul sand");
		return stack;
	}

	private static ItemStack makePoseidonsWrath(MinecraftServer server) {
		ItemStack stack = new ItemStack(Items.TRIDENT);
		// Base trident damage modifier is +8.0; +3 damage = +11.0
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, weaponMods(11.0, BASE_SWORD_SPEED - PLAYER_BASE_SPEED, 0.0));
		Registry<Enchantment> enchReg = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
		Holder<Enchantment> riptide = enchReg.getOrThrow(Enchantments.RIPTIDE);
		ItemEnchantments.Mutable ench = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
		ench.set(riptide, 4);
		stack.set(DataComponents.ENCHANTMENTS, ench.toImmutable());
		tagItem(stack, POSEIDONS_WRATH, "Poseidon's Wrath", ChatFormatting.DARK_AQUA, 5000,
			"Oceania Weapon",
			"Diamond Sword Speed | +3 Damage | Riptide IV",
			"5% Summon 5 allied Drowned on hit",
			"Passive (Hand): +150% swim speed, +50% in rain",
			"Passive (Hand): 1.5x damage in water");
		return stack;
	}

	private static ItemStack makeJungleSword() {
		ItemStack stack = new ItemStack(Items.NETHERITE_SWORD);
		double speed = BASE_SWORD_SPEED * 1.5;
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, weaponMods(BASE_SWORD_MOD_DAMAGE + 2.0, speed - PLAYER_BASE_SPEED, 1.0));
		tagItem(stack, JUNGLE_SWORD, "Jungle Sword", ChatFormatting.GREEN, 5000,
			"South America Weapon",
			"Fast Speed (+50%) | +1 Range | +2 Damage",
			"5% Poison II (1m)",
			"Passive (Hand): +125% speed in Jungle",
			"Passive (Hand): 5-block jump height");
		return stack;
	}

	private static ItemStack makeDoubleDagger() {
		ItemStack stack = new ItemStack(Items.NETHERITE_SWORD);
		double speed = BASE_SWORD_SPEED * 2.5; // +150% faster = 4.0 attacks/sec (0.0 mod)
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, weaponMods(BASE_SWORD_MOD_DAMAGE + 2.0, speed - PLAYER_BASE_SPEED, -1.0));
		tagItem(stack, DOUBLE_DAGGER, "Double Dagger", ChatFormatting.RED, 5000,
			"Fast Speed (+150%) | -1 Range | +2 Damage",
			"15% Steal 10% of enemy's health",
			"Right-Click: Snowball burst knockback (2m CD)",
			"Passive (Hand): +75% land speed, 2x land dmg");
		return stack;
	}

	private static ItemStack makeContinentalWings() {
		ItemStack stack = new ItemStack(Items.ELYTRA);
		stack.set(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
			.setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
			.setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, ContinentalMod.id(CONTINENTAL_WINGS)))
			.setDamageOnHurt(false)
			.build());
		tagItem(stack, CONTINENTAL_WINGS, "Continental Wings", ChatFormatting.LIGHT_PURPLE, 2500,
			"2500 Durability",
			"Infinite Flight: Hold Sneak while gliding to boost",
			"No fireworks needed");
		return stack;
	}

	private static ItemStack makeArmor(Item baseItem, String id, String name, ChatFormatting color, int durability,
									   EquipmentSlotGroup slot, double armorValue, String effectLine, String statLine) {
		ItemStack stack = new ItemStack(baseItem);
		ItemAttributeModifiers mods = ItemAttributeModifiers.builder()
			.add(Attributes.ARMOR, new AttributeModifier(ARMOR_MOD_ID, armorValue, AttributeModifier.Operation.ADD_VALUE), slot)
			.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(TOUGH_MOD_ID, 3.0, AttributeModifier.Operation.ADD_VALUE), slot)
			.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(KB_MOD_ID, 2.0, AttributeModifier.Operation.ADD_VALUE), slot)
			.build();
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, mods);
		tagItem(stack, id, name, color, durability, "Secret Continental Armor", statLine, "+3 Hearts (stacks per piece)", effectLine);
		return stack;
	}
}

package com.earthsmp.continental;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class ContinentalTickHandler {
	private static final Identifier SPEED_BONUS_ID = ContinentalMod.id("passive_speed");
	private static final Identifier WATER_BONUS_ID = ContinentalMod.id("passive_water_speed");
	private static final Identifier JUMP_BONUS_ID = ContinentalMod.id("passive_jump");
	private static final Identifier SAFE_FALL_ID = ContinentalMod.id("passive_safe_fall");
	private static final Identifier FALL_DMG_ID = ContinentalMod.id("passive_fall_damage");
	private static final Identifier HP_CROWN_ID = ContinentalMod.id("armor_hp_crown");
	private static final Identifier HP_CAPE_ID = ContinentalMod.id("armor_hp_cape");
	private static final Identifier HP_LEGS_ID = ContinentalMod.id("armor_hp_leggings");
	private static final Identifier HP_BOOTS_ID = ContinentalMod.id("armor_hp_boots");

	private ContinentalTickHandler() {}

	public static void onEndTick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			tickPlayerPassives(player);
		}
		tickTimedDebuffs(server);
		tickRooted(server);
		tickPhasing(server);
		tickAlliedDrowned(server);
	}

	private static void tickPlayerPassives(ServerPlayer player) {
		if (!player.isAlive()) {
			return;
		}
		// Refresh short-duration potion effects every tick so they stay permanent while equipped/held and disappear immediately when unequipped
		if (ContinentalItems.isHeld(player, ContinentalItems.DEATH_SCYTHE)) {
			refreshEffect(player, MobEffects.STRENGTH, 0);
		}
		if (ContinentalItems.isHeld(player, ContinentalItems.SUN_STAFF)) {
			refreshEffect(player, MobEffects.RESISTANCE, 1);
		}
		if (ContinentalItems.isArmorEquipped(player, EquipmentSlot.HEAD, ContinentalItems.CONTINENTAL_CROWN)) {
			refreshEffect(player, MobEffects.FIRE_RESISTANCE, 0);
			setTransientModifier(player, Attributes.MAX_HEALTH, HP_CROWN_ID, 6.0, AttributeModifier.Operation.ADD_VALUE);
		} else {
			setTransientModifier(player, Attributes.MAX_HEALTH, HP_CROWN_ID, 0.0, AttributeModifier.Operation.ADD_VALUE);
		}
		if (ContinentalItems.isArmorEquipped(player, EquipmentSlot.CHEST, ContinentalItems.CONTINENTAL_CAPE)) {
			refreshEffect(player, MobEffects.RESISTANCE, 0);
			setTransientModifier(player, Attributes.MAX_HEALTH, HP_CAPE_ID, 6.0, AttributeModifier.Operation.ADD_VALUE);
		} else {
			setTransientModifier(player, Attributes.MAX_HEALTH, HP_CAPE_ID, 0.0, AttributeModifier.Operation.ADD_VALUE);
		}
		if (ContinentalItems.isArmorEquipped(player, EquipmentSlot.CHEST, ContinentalItems.CONTINENTAL_WINGS)) {
			tickContinentalWings(player);
		}
		if (ContinentalItems.isArmorEquipped(player, EquipmentSlot.LEGS, ContinentalItems.CONTINENTAL_LEGGINGS)) {
			refreshEffect(player, MobEffects.SPEED, 1);
			setTransientModifier(player, Attributes.MAX_HEALTH, HP_LEGS_ID, 6.0, AttributeModifier.Operation.ADD_VALUE);
		} else {
			setTransientModifier(player, Attributes.MAX_HEALTH, HP_LEGS_ID, 0.0, AttributeModifier.Operation.ADD_VALUE);
		}
		if (ContinentalItems.isArmorEquipped(player, EquipmentSlot.FEET, ContinentalItems.CONTINENTAL_BOOTS)) {
			refreshEffect(player, MobEffects.REGENERATION, 1);
			setTransientModifier(player, Attributes.MAX_HEALTH, HP_BOOTS_ID, 6.0, AttributeModifier.Operation.ADD_VALUE);
		} else {
			setTransientModifier(player, Attributes.MAX_HEALTH, HP_BOOTS_ID, 0.0, AttributeModifier.Operation.ADD_VALUE);
		}
		if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		}

		// Dynamic speed multipliers (pick highest applicable bonus)
		ServerLevel level = (ServerLevel) player.level();
		BlockPos belowPos = player.blockPosition().below();
		Block below = level.getBlockState(belowPos).getBlock();
		Block inside = level.getBlockState(player.blockPosition()).getBlock();

		double speedBonus = 0.0;
		if (ContinentalItems.isHeld(player, ContinentalItems.ICE_HAMMER) && (isSnowOrIce(below) || isSnowOrIce(inside))) {
			speedBonus = Math.max(speedBonus, 1.25);
		}
		if (ContinentalItems.isHeld(player, ContinentalItems.DESERT_SPEAR) && (isSandOrSoulSand(below) || isSandOrSoulSand(inside))) {
			speedBonus = Math.max(speedBonus, 1.25);
		}
		if (ContinentalItems.isHeld(player, ContinentalItems.POSEIDONS_WRATH) && level.isRaining() && !player.isInWater()) {
			speedBonus = Math.max(speedBonus, 0.50);
		}
		if (ContinentalItems.isHeld(player, ContinentalItems.JUNGLE_SWORD) && isInJungle(level, player.blockPosition())) {
			speedBonus = Math.max(speedBonus, 1.25);
		}
		if (ContinentalItems.isHeld(player, ContinentalItems.DOUBLE_DAGGER) && !player.isInWater()) {
			speedBonus = Math.max(speedBonus, 0.75);
		}

		setTransientModifier(player, Attributes.MOVEMENT_SPEED, SPEED_BONUS_ID, speedBonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

		// Poseidon's Wrath swim speed (+150%)
		double waterBonus = (ContinentalItems.isHeld(player, ContinentalItems.POSEIDONS_WRATH)) ? 1.50 : 0.0;
		setTransientModifier(player, Attributes.WATER_MOVEMENT_EFFICIENCY, WATER_BONUS_ID, waterBonus, AttributeModifier.Operation.ADD_VALUE);

		// Ice Hammer 2x fall damage while held in main hand or off hand
		if (ContinentalItems.isHeld(player, ContinentalItems.ICE_HAMMER)) {
			setTransientModifier(player, Attributes.FALL_DAMAGE_MULTIPLIER, FALL_DMG_ID, 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		} else {
			setTransientModifier(player, Attributes.FALL_DAMAGE_MULTIPLIER, FALL_DMG_ID, 0.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		}

		// Jungle Sword 5-block jump (base jump_strength 0.42 -> ~1.25 blocks; +0.42 = 0.84 -> ~5 blocks) + safe fall buffer
		if (ContinentalItems.isHeld(player, ContinentalItems.JUNGLE_SWORD)) {
			setTransientModifier(player, Attributes.JUMP_STRENGTH, JUMP_BONUS_ID, 0.42, AttributeModifier.Operation.ADD_VALUE);
			setTransientModifier(player, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_ID, 4.0, AttributeModifier.Operation.ADD_VALUE);
		} else {
			setTransientModifier(player, Attributes.JUMP_STRENGTH, JUMP_BONUS_ID, 0.0, AttributeModifier.Operation.ADD_VALUE);
			setTransientModifier(player, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_ID, 0.0, AttributeModifier.Operation.ADD_VALUE);
		}
	}

	private static void tickContinentalWings(ServerPlayer player) {
		if (!player.isFallFlying() || !player.isShiftKeyDown()) {
			return;
		}
		ServerLevel level = (ServerLevel) player.level();
		long gameTime = level.getGameTime();
		if (gameTime % 2 == 0) {
			Vec3 look = player.getLookAngle();
			Vec3 cur = player.getDeltaMovement();
			double targetSpeed = 1.6;
			Vec3 next = cur.add(
				look.x * 0.12 + (look.x * targetSpeed - cur.x) * 0.5,
				look.y * 0.12 + (look.y * targetSpeed - cur.y) * 0.5,
				look.z * 0.12 + (look.z * targetSpeed - cur.z) * 0.5
			);
			double maxSpeed = 1.85;
			if (next.lengthSqr() > maxSpeed * maxSpeed) {
				next = next.normalize().scale(maxSpeed);
			}
			player.setDeltaMovement(next);
			player.connection.send(new ClientboundSetEntityMotionPacket(player));
			level.sendParticles(ParticleTypes.CLOUD, player.getX() - look.x * 0.5, player.getY() + 0.5, player.getZ() - look.z * 0.5, 2, 0.15, 0.15, 0.15, 0.01);
		}
		if (gameTime % 12 == 0) {
			player.playSound(SoundEvents.PHANTOM_FLAP, 0.25f, 1.35f);
		}
	}

	private static void refreshEffect(ServerPlayer player, Holder<MobEffect> effect, int amplifier) {
		MobEffectInstance existing = player.getEffect(effect);
		if (existing == null || existing.getAmplifier() < amplifier || (existing.getAmplifier() == amplifier && existing.getDuration() < 25)) {
			player.addEffect(new MobEffectInstance(effect, 40, amplifier, true, false, true));
		}
	}

	private static void setTransientModifier(ServerPlayer player, Holder<Attribute> attr, Identifier id, double value, AttributeModifier.Operation op) {
		AttributeInstance inst = player.getAttribute(attr);
		if (inst == null) {
			return;
		}
		if (value == 0.0) {
			inst.removeModifier(id);
			return;
		}
		AttributeModifier existing = inst.getModifier(id);
		if (existing == null || Double.compare(existing.amount(), value) != 0) {
			inst.addOrUpdateTransientModifier(new AttributeModifier(id, value, op));
		}
	}

	private static boolean isSnowOrIce(Block b) {
		return b == Blocks.SNOW || b == Blocks.SNOW_BLOCK || b == Blocks.POWDER_SNOW
			|| b == Blocks.ICE || b == Blocks.PACKED_ICE || b == Blocks.BLUE_ICE
			|| b == Blocks.FROSTED_ICE || b == Blocks.BRITTLE_ICE || b == Blocks.PACKED_ICE_BRICKS;
	}

	private static boolean isSandOrSoulSand(Block b) {
		return b == Blocks.SAND || b == Blocks.RED_SAND || b == Blocks.SUSPICIOUS_SAND
			|| b == Blocks.SOUL_SAND || b == Blocks.SOUL_SOIL;
	}

	private static boolean isInJungle(ServerLevel level, BlockPos pos) {
		return level.getBiome(pos).is(BiomeTags.IS_JUNGLE);
	}

	private static void tickTimedDebuffs(MinecraftServer server) {
		// Bleeding: 1.0 dmg (half heart) every 5s (100 ticks)
		tickDebuffMap(server, ContinentalState.BLEEDING, 100, (level, entity, attacker) -> {
			entity.hurtServer(level, level.damageSources().generic(), 1.0f);
			level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, entity.getX(), entity.getY() + 1.0, entity.getZ(), 2, 0.2, 0.3, 0.2, 0.02);
		});
		// Sun Burn: 1.0 fire dmg every 1s (20 ticks) even if wet or swimming
		tickDebuffMap(server, ContinentalState.SUN_BURN, 20, (level, entity, attacker) -> {
			entity.hurtServer(level, level.damageSources().onFire(), 1.0f);
			level.sendParticles(ParticleTypes.FLAME, entity.getX(), entity.getY() + 1.0, entity.getZ(), 5, 0.25, 0.4, 0.25, 0.02);
		});
		// Freezing: keep frozen & deal 1.0 freeze dmg every 2s (40 ticks)
		tickDebuffMap(server, ContinentalState.FREEZING, 40, (level, entity, attacker) -> {
			entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), 200));
			entity.hurtServer(level, level.damageSources().freeze(), 1.0f);
			level.sendParticles(ParticleTypes.SNOWFLAKE, entity.getX(), entity.getY() + 1.0, entity.getZ(), 6, 0.3, 0.4, 0.3, 0.02);
		});
	}

	@FunctionalInterface
	private interface DebuffAction {
		void apply(ServerLevel level, LivingEntity target, Entity attacker);
	}

	private static void tickDebuffMap(MinecraftServer server, Map<UUID, ContinentalState.TimedDebuff> map, int interval, DebuffAction action) {
		Iterator<Map.Entry<UUID, ContinentalState.TimedDebuff>> it = map.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, ContinentalState.TimedDebuff> entry = it.next();
			ContinentalState.TimedDebuff debuff = entry.getValue();
			LivingEntity entity = findLiving(server, entry.getKey());
			if (entity == null || !entity.isAlive() || debuff.ticksLeft <= 0) {
				it.remove();
				continue;
			}
			debuff.ticksLeft--;
			debuff.tickCounter++;
			if (debuff.tickCounter >= interval) {
				debuff.tickCounter = 0;
				Entity attacker = findEntity(server, debuff.attackerId);
				action.apply((ServerLevel) entity.level(), entity, attacker);
			}
		}
	}

	private static void tickRooted(MinecraftServer server) {
		Iterator<Map.Entry<UUID, ContinentalState.RootState>> it = ContinentalState.ROOTED.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, ContinentalState.RootState> entry = it.next();
			ContinentalState.RootState root = entry.getValue();
			LivingEntity entity = findLiving(server, entry.getKey());
			if (entity == null || !entity.isAlive() || root.ticksLeft <= 0) {
				it.remove();
				continue;
			}
			root.ticksLeft--;
			entity.setDeltaMovement(Vec3.ZERO);
			if (entity.distanceToSqr(root.x, root.y, root.z) > 0.25) {
				entity.teleportTo(root.x, root.y, root.z);
			}
		}
	}

	private static void tickPhasing(MinecraftServer server) {
		Iterator<Map.Entry<UUID, ContinentalState.PhaseState>> it = ContinentalState.PHASING.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, ContinentalState.PhaseState> entry = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			ContinentalState.PhaseState state = entry.getValue();
			if (player == null) {
				it.remove();
				continue;
			}
			state.ticksLeft--;
			if (state.ticksLeft <= 0 || !player.isAlive()) {
				it.remove();
				ensureSafePosition(player);
				player.setGameMode(state.previousMode);
			}
		}
	}

	private static void ensureSafePosition(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		BlockPos pos = player.blockPosition();
		if (isSafeStanding(level, pos)) {
			return;
		}
		for (int dy = 1; dy <= 12; dy++) {
			BlockPos up = pos.above(dy);
			if (isSafeStanding(level, up)) {
				player.teleportTo(up.getX() + 0.5, up.getY(), up.getZ() + 0.5);
				return;
			}
		}
	}

	private static boolean isSafeStanding(ServerLevel level, BlockPos pos) {
		return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
			&& level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty();
	}

	private static void tickAlliedDrowned(MinecraftServer server) {
		Iterator<Map.Entry<UUID, ContinentalState.AlliedDrowned>> it = ContinentalState.ALLIED_DROWNED.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, ContinentalState.AlliedDrowned> entry = it.next();
			ContinentalState.AlliedDrowned info = entry.getValue();
			Entity e = findEntity(server, entry.getKey());
			if (!(e instanceof Drowned drowned) || !drowned.isAlive()) {
				it.remove();
				continue;
			}
			info.ticksLeft--;
			LivingEntity target = findLiving(server, info.targetId);
			if (info.ticksLeft <= 0 || target == null || !target.isAlive()) {
				drowned.discard();
				it.remove();
				continue;
			}
			if (drowned.getTarget() != target) {
				drowned.setTarget(target);
			}
		}
	}

	private static LivingEntity findLiving(MinecraftServer server, UUID id) {
		Entity e = findEntity(server, id);
		return e instanceof LivingEntity le ? le : null;
	}

	private static Entity findEntity(MinecraftServer server, UUID id) {
		if (id == null) {
			return null;
		}
		for (ServerLevel level : server.getAllLevels()) {
			Entity e = level.getEntity(id);
			if (e != null) {
				return e;
			}
		}
		return null;
	}
}

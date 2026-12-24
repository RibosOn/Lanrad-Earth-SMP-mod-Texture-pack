package com.earthsmp.continental;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class ContinentalCombat {
	private static final long SUN_STAFF_COOLDOWN = 200L;     // 10s
	private static final long DESERT_SPEAR_COOLDOWN = 300L;  // 15s
	private static final long DOUBLE_DAGGER_COOLDOWN = 2400L; // 2m

	private ContinentalCombat() {}

	public static InteractionResult handleRightClick(ServerPlayer player, ItemStack stack, InteractionHand hand) {
		String id = ContinentalItems.getId(stack);
		if (id.isEmpty()) {
			return null;
		}
		ServerLevel level = (ServerLevel) player.level();
		long now = level.getGameTime();

		switch (id) {
			case ContinentalItems.SUN_STAFF -> {
				if (ContinentalState.isOnCooldown(player.getUUID(), "sun_lunge", now)) {
					long sec = (ContinentalState.remainingCooldownTicks(player.getUUID(), "sun_lunge", now) + 19) / 20;
					player.sendOverlayMessage(Component.literal("Sun Staff lunge on cooldown (" + sec + "s)").withStyle(ChatFormatting.RED));
					return InteractionResult.FAIL;
				}
				ContinentalState.setCooldown(player.getUUID(), "sun_lunge", now, SUN_STAFF_COOLDOWN);
				Vec3 look = player.getLookAngle().normalize();
				// Impulse tuned to propel ~15 blocks horizontally/along look direction
				Vec3 vel = new Vec3(look.x * 2.7, Math.max(0.35, look.y * 1.9 + 0.25), look.z * 2.7);
				player.setDeltaMovement(vel);
				player.connection.send(new ClientboundSetEntityMotionPacket(player));
				level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 25, 0.4, 0.4, 0.4, 0.08);
				player.playSound(SoundEvents.FIRECHARGE_USE, 1.0f, 1.0f);
				return InteractionResult.SUCCESS;
			}
			case ContinentalItems.DESERT_SPEAR -> {
				// Always lock vanilla spear right-click action
				if (ContinentalState.PHASING.containsKey(player.getUUID())) {
					return InteractionResult.FAIL;
				}
				if (ContinentalState.isOnCooldown(player.getUUID(), "desert_phase", now)) {
					long sec = (ContinentalState.remainingCooldownTicks(player.getUUID(), "desert_phase", now) + 19) / 20;
					player.sendOverlayMessage(Component.literal("Desert Spear phase on cooldown (" + sec + "s)").withStyle(ChatFormatting.RED));
					return InteractionResult.FAIL;
				}
				GameType prev = player.gameMode();
				if (prev == GameType.SPECTATOR) {
					prev = GameType.SURVIVAL;
				}
				ContinentalState.setCooldown(player.getUUID(), "desert_phase", now, DESERT_SPEAR_COOLDOWN);
				ContinentalState.PHASING.put(player.getUUID(), new ContinentalState.PhaseState(60, prev));
				player.setGameMode(GameType.SPECTATOR);
				player.sendOverlayMessage(Component.literal("Phasing through walls (3s)").withStyle(ChatFormatting.YELLOW));
				level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.4, 0.6, 0.4, 0.05);
				return InteractionResult.SUCCESS;
			}
			case ContinentalItems.DOUBLE_DAGGER -> {
				if (ContinentalState.isOnCooldown(player.getUUID(), "dagger_burst", now)) {
					long sec = (ContinentalState.remainingCooldownTicks(player.getUUID(), "dagger_burst", now) + 19) / 20;
					player.sendOverlayMessage(Component.literal("Snowball burst on cooldown (" + sec + "s)").withStyle(ChatFormatting.RED));
					return InteractionResult.FAIL;
				}
				ContinentalState.setCooldown(player.getUUID(), "dagger_burst", now, DOUBLE_DAGGER_COOLDOWN);
				int count = 16;
				for (int i = 0; i < count; i++) {
					double angle = (2.0 * Math.PI * i) / count;
					double dx = Math.cos(angle);
					double dz = Math.sin(angle);
					Snowball ball = new Snowball(level, player, new ItemStack(Items.SNOWBALL));
					ball.setPos(player.getX() + dx * 0.6, player.getY() + 1.2, player.getZ() + dz * 0.6);
					ball.shoot(dx, 0.12, dz, 1.4f, 1.0f);
					level.addFreshEntity(ball);
				}
				// Push nearby enemies ~10 blocks back immediately
				AABB box = player.getBoundingBox().inflate(6.0);
				List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
				for (LivingEntity target : nearby) {
					Vec3 dir = new Vec3(target.getX() - player.getX(), 0.0, target.getZ() - player.getZ());
					if (dir.lengthSqr() < 1e-4) {
						dir = new Vec3(1.0, 0.0, 0.0);
					} else {
						dir = dir.normalize();
					}
					target.setDeltaMovement(dir.x * 2.1, 0.5, dir.z * 2.1);
					if (target instanceof ServerPlayer sp) {
						sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
					}
				}
				level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.0, player.getZ(), 40, 1.2, 0.5, 1.2, 0.15);
				player.playSound(SoundEvents.SNOWBALL_THROW, 1.2f, 0.9f);
				return InteractionResult.SUCCESS;
			}
			default -> {
				return null;
			}
		}
	}

	public static float modifyDamage(ServerPlayer attacker, LivingEntity target, float amount) {
		String id = ContinentalItems.getId(attacker.getMainHandItem());
		if (id.isEmpty()) {
			return amount;
		}
		if (ContinentalItems.POSEIDONS_WRATH.equals(id) && attacker.isInWater()) {
			return amount * 1.5f;
		}
		if (ContinentalItems.DOUBLE_DAGGER.equals(id) && !attacker.isInWater()) {
			return amount * 2.0f;
		}
		return amount;
	}

	public static float getIceHammerBonus(ServerPlayer attacker, float baseAmount) {
		float strength = ContinentalState.LAST_ATTACK_STRENGTH.getOrDefault(attacker.getUUID(), 1.0f);
		double fall = ContinentalState.LAST_FALL_DISTANCE.getOrDefault(attacker.getUUID(), attacker.fallDistance);
		float flatBonus = strength >= 0.95f ? 5.0f : 3.0f;
		// Base player jump is ~1.25 blocks; every 1 block higher grants +10% damage boost
		int extraBlocks = (int) Math.max(0.0, Math.floor(fall - 1.25));
		double totalBase = Math.max(0.0, baseAmount) + flatBonus;
		double boosted = totalBase * (1.0 + 0.10 * extraBlocks);
		return (float) Math.max(0.0, boosted - baseAmount);
	}

	public static void onWeaponHit(ServerPlayer attacker, LivingEntity target, float actualDamageDealt) {
		String id = ContinentalItems.getId(attacker.getMainHandItem());
		if (id.isEmpty() || !target.isAlive()) {
			return;
		}
		ServerLevel level = (ServerLevel) attacker.level();
		ThreadLocalRandom rng = ThreadLocalRandom.current();

		switch (id) {
			case ContinentalItems.DEATH_SCYTHE -> {
				if (rng.nextDouble() < 0.05) {
					ContinentalState.BLEEDING.put(target.getUUID(), new ContinentalState.TimedDebuff(1200, attacker.getUUID()));
					if (target instanceof ServerPlayer sp) {
						sp.sendOverlayMessage(Component.literal("You are bleeding! (1m)").withStyle(ChatFormatting.DARK_RED));
					}
				}
				if (rng.nextDouble() < 0.25 && actualDamageDealt > 0.0f) {
					attacker.heal(actualDamageDealt);
					level.sendParticles(ParticleTypes.HEART, attacker.getX(), attacker.getY() + 1.5, attacker.getZ(), 4, 0.3, 0.3, 0.3, 0.02);
				}
			}
			case ContinentalItems.SUN_STAFF -> {
				if (rng.nextDouble() < 0.10) {
					ContinentalState.SUN_BURN.put(target.getUUID(), new ContinentalState.TimedDebuff(1200, attacker.getUUID()));
					if (target instanceof ServerPlayer sp) {
						sp.sendOverlayMessage(Component.literal("Afflicted with Sun Burn! (1m)").withStyle(ChatFormatting.GOLD));
					}
				}
			}
			case ContinentalItems.ICE_HAMMER -> {
				if (rng.nextDouble() < 0.05) {
					ContinentalState.FREEZING.put(target.getUUID(), new ContinentalState.TimedDebuff(1200, attacker.getUUID()));
					target.setTicksFrozen(Math.max(target.getTicksFrozen(), 200));
					target.hurtServer(level, level.damageSources().freeze(), 2.0f);
					if (target instanceof ServerPlayer sp) {
						sp.sendOverlayMessage(Component.literal("Frozen solid! (1m)").withStyle(ChatFormatting.AQUA));
					}
				}
				if (rng.nextDouble() < 0.05) {
					ContinentalState.ROOTED.put(target.getUUID(), new ContinentalState.RootState(200, target.getX(), target.getY(), target.getZ()));
					target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 10, false, true));
					if (target instanceof ServerPlayer sp) {
						sp.sendOverlayMessage(Component.literal("Rooted in place! (10s)").withStyle(ChatFormatting.AQUA));
					}
				}
			}
			case ContinentalItems.DESERT_SPEAR -> {
				if (rng.nextDouble() < 0.05) {
					target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 1200, 2, false, true));
				}
				if (rng.nextDouble() < 0.05) {
					Vec3 cur = target.getDeltaMovement();
					// Velocity ~1.12 gives ~7-block apex under vanilla gravity
					target.setDeltaMovement(cur.x, 1.12, cur.z);
					if (target instanceof ServerPlayer sp) {
						sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
					}
				}
				if (rng.nextDouble() < 0.25 && actualDamageDealt > 0.0f) {
					attacker.heal(actualDamageDealt * 0.5f);
					level.sendParticles(ParticleTypes.HEART, attacker.getX(), attacker.getY() + 1.5, attacker.getZ(), 3, 0.3, 0.3, 0.3, 0.02);
				}
			}
			case ContinentalItems.POSEIDONS_WRATH -> {
				if (rng.nextDouble() < 0.05) {
					spawnAlliedDrowned(level, attacker, target, 5);
				}
			}
			case ContinentalItems.JUNGLE_SWORD -> {
				if (rng.nextDouble() < 0.05) {
					target.addEffect(new MobEffectInstance(MobEffects.POISON, 1200, 1, false, true));
				}
			}
			case ContinentalItems.DOUBLE_DAGGER -> {
				if (rng.nextDouble() < 0.15) {
					float steal = target.getHealth() * 0.10f;
					if (steal > 0.0f) {
						target.setHealth(Math.max(1.0f, target.getHealth() - steal));
						attacker.heal(steal);
						level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + 1.0, target.getZ(), 5, 0.3, 0.3, 0.3, 0.05);
					}
				}
			}
			default -> {}
		}
	}

	private static void spawnAlliedDrowned(ServerLevel level, ServerPlayer owner, LivingEntity target, int count) {
		for (int i = 0; i < count; i++) {
			Drowned drowned = EntityTypes.DROWNED.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (drowned == null) {
				continue;
			}
			double angle = (2.0 * Math.PI * i) / count;
			double sx = target.getX() + Math.cos(angle) * 2.5;
			double sz = target.getZ() + Math.sin(angle) * 2.5;
			BlockPos safe = BlockPos.containing(sx, target.getY(), sz);
			drowned.setPos(safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5);
			drowned.setCustomName(Component.literal(owner.getName().getString() + "'s Drowned").withStyle(ChatFormatting.DARK_AQUA));
			drowned.setPersistenceRequired();
			drowned.setTarget(target);
			if (level.addFreshEntity(drowned)) {
				ContinentalState.ALLIED_DROWNED.put(drowned.getUUID(), new ContinentalState.AlliedDrowned(owner.getUUID(), target.getUUID(), 1200));
			}
		}
	}

	public static void onEnchantedGoldenAppleEaten(LivingEntity entity) {
		if (!(entity instanceof ServerPlayer player)) {
			return;
		}
		if (ContinentalItems.isHeld(player, ContinentalItems.SUN_STAFF)) {
			if (ThreadLocalRandom.current().nextDouble() < 0.50) {
				player.setHealth(player.getMaxHealth());
				player.sendOverlayMessage(Component.literal("Sun Staff restored you to full health!").withStyle(ChatFormatting.GOLD));
				ServerLevel level = (ServerLevel) player.level();
				level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.4, 0.6, 0.4, 0.15);
			}
		}
	}
}

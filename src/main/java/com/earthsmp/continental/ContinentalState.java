package com.earthsmp.continental;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ContinentalState {
	public static final class TimedDebuff {
		public int ticksLeft;
		public int tickCounter;
		public final UUID attackerId;

		public TimedDebuff(int ticksLeft, UUID attackerId) {
			this.ticksLeft = ticksLeft;
			this.tickCounter = 0;
			this.attackerId = attackerId;
		}
	}

	public static final class RootState {
		public int ticksLeft;
		public final double x, y, z;

		public RootState(int ticksLeft, double x, double y, double z) {
			this.ticksLeft = ticksLeft;
			this.x = x;
			this.y = y;
			this.z = z;
		}
	}

	public static final class PhaseState {
		public int ticksLeft;
		public final GameType previousMode;

		public PhaseState(int ticksLeft, GameType previousMode) {
			this.ticksLeft = ticksLeft;
			this.previousMode = previousMode;
		}
	}

	public static final class AlliedDrowned {
		public final UUID ownerId;
		public final UUID targetId;
		public int ticksLeft;

		public AlliedDrowned(UUID ownerId, UUID targetId, int ticksLeft) {
			this.ownerId = ownerId;
			this.targetId = targetId;
			this.ticksLeft = ticksLeft;
		}
	}

	public static final Map<UUID, TimedDebuff> BLEEDING = new ConcurrentHashMap<>();
	public static final Map<UUID, TimedDebuff> SUN_BURN = new ConcurrentHashMap<>();
	public static final Map<UUID, TimedDebuff> FREEZING = new ConcurrentHashMap<>();
	public static final Map<UUID, RootState> ROOTED = new ConcurrentHashMap<>();
	public static final Map<UUID, PhaseState> PHASING = new ConcurrentHashMap<>();
	public static final Map<UUID, AlliedDrowned> ALLIED_DROWNED = new ConcurrentHashMap<>();
	public static final Map<String, Long> COOLDOWNS = new ConcurrentHashMap<>();

	public static final Map<UUID, Float> LAST_ATTACK_STRENGTH = new ConcurrentHashMap<>();
	public static final Map<UUID, Double> LAST_FALL_DISTANCE = new ConcurrentHashMap<>();

	private ContinentalState() {}

	public static boolean isOnCooldown(UUID playerId, String ability, long gameTime) {
		long readyAt = COOLDOWNS.getOrDefault(playerId + ":" + ability, 0L);
		return gameTime < readyAt;
	}

	public static long remainingCooldownTicks(UUID playerId, String ability, long gameTime) {
		long readyAt = COOLDOWNS.getOrDefault(playerId + ":" + ability, 0L);
		return Math.max(0L, readyAt - gameTime);
	}

	public static void setCooldown(UUID playerId, String ability, long gameTime, long durationTicks) {
		COOLDOWNS.put(playerId + ":" + ability, gameTime + durationTicks);
	}

	public static void onPlayerDisconnect(ServerPlayer player) {
		PhaseState phase = PHASING.remove(player.getUUID());
		if (phase != null) {
			player.setGameMode(phase.previousMode);
		}
		LAST_ATTACK_STRENGTH.remove(player.getUUID());
		LAST_FALL_DISTANCE.remove(player.getUUID());
	}

	public static void onServerStopping(MinecraftServer server) {
		for (Map.Entry<UUID, PhaseState> entry : PHASING.entrySet()) {
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			if (player != null) {
				player.setGameMode(entry.getValue().previousMode);
			}
		}
		PHASING.clear();
		BLEEDING.clear();
		SUN_BURN.clear();
		FREEZING.clear();
		ROOTED.clear();
		ALLIED_DROWNED.clear();
		LAST_ATTACK_STRENGTH.clear();
		LAST_FALL_DISTANCE.clear();
	}
}

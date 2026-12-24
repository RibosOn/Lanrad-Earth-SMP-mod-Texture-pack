package com.earthsmp.continental.mixin;

import com.earthsmp.continental.ContinentalState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerAttackMixin {
	@Inject(method = "attack", at = @At("HEAD"))
	private void continental$capturePreAttack(Entity target, CallbackInfo ci) {
		Player self = (Player) (Object) this;
		ContinentalState.LAST_ATTACK_STRENGTH.put(self.getUUID(), self.getAttackStrengthScale(0.5f));
		ContinentalState.LAST_FALL_DISTANCE.put(self.getUUID(), self.fallDistance);
	}
}

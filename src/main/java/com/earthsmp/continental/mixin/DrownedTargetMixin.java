package com.earthsmp.continental.mixin;

import com.earthsmp.continental.ContinentalState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class DrownedTargetMixin {
	@Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
	private void continental$protectOwner(LivingEntity target, CallbackInfo ci) {
		if (target == null) {
			return;
		}
		Mob self = (Mob) (Object) this;
		ContinentalState.AlliedDrowned info = ContinentalState.ALLIED_DROWNED.get(self.getUUID());
		if (info == null) {
			return;
		}
		if (target.getUUID().equals(info.ownerId)) {
			ci.cancel();
			return;
		}
		ContinentalState.AlliedDrowned targetInfo = ContinentalState.ALLIED_DROWNED.get(target.getUUID());
		if (targetInfo != null && targetInfo.ownerId.equals(info.ownerId)) {
			ci.cancel();
		}
	}
}

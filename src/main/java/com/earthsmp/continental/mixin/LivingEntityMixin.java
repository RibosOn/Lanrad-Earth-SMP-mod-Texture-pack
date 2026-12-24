package com.earthsmp.continental.mixin;

import com.earthsmp.continental.ContinentalCombat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	@Unique
	private float continental$preHurtHealth = -1.0f;

	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float continental$modifyDamage(float amount, ServerLevel level, DamageSource source) {
		if (source.getEntity() instanceof ServerPlayer attacker && source.getDirectEntity() == attacker) {
			return ContinentalCombat.modifyDamage(attacker, (LivingEntity) (Object) this, amount);
		}
		return amount;
	}

	@Inject(method = "hurtServer", at = @At("HEAD"))
	private void continental$recordHealth(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		this.continental$preHurtHealth = ((LivingEntity) (Object) this).getHealth();
	}

	@Inject(method = "hurtServer", at = @At("RETURN"))
	private void continental$afterHurt(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (Boolean.TRUE.equals(cir.getReturnValue())
			&& source.getEntity() instanceof ServerPlayer attacker
			&& source.getDirectEntity() == attacker) {
			LivingEntity target = (LivingEntity) (Object) this;
			float dealt = Math.max(0.0f, this.continental$preHurtHealth - target.getHealth());
			ContinentalCombat.onWeaponHit(attacker, target, dealt);
		}
		this.continental$preHurtHealth = -1.0f;
	}

	@Inject(method = "completeUsingItem", at = @At("HEAD"))
	private void continental$onCompleteUsingItem(CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!self.level().isClientSide() && self.getUseItem().is(Items.ENCHANTED_GOLDEN_APPLE)) {
			ContinentalCombat.onEnchantedGoldenAppleEaten(self);
		}
	}
}

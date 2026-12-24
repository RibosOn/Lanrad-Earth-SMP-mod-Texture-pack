package com.earthsmp.continental.mixin;

import com.earthsmp.continental.ContinentalCombat;
import com.earthsmp.continental.ContinentalItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MaceItem.class)
public class MaceItemMixin {
	@Inject(method = "canSmashAttack", at = @At("HEAD"), cancellable = true)
	private static void continental$disableNormalSmash(LivingEntity attacker, CallbackInfoReturnable<Boolean> cir) {
		if (ContinentalItems.ICE_HAMMER.equals(ContinentalItems.getId(attacker.getMainHandItem()))) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "hurtEnemy", at = @At("HEAD"), cancellable = true)
	private void continental$disableNormalHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker, CallbackInfo ci) {
		if (ContinentalItems.ICE_HAMMER.equals(ContinentalItems.getId(stack))) {
			ci.cancel();
		}
	}

	@Inject(method = "postHurtEnemy", at = @At("HEAD"), cancellable = true)
	private void continental$disableNormalPostHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker, CallbackInfo ci) {
		if (ContinentalItems.ICE_HAMMER.equals(ContinentalItems.getId(stack))) {
			ci.cancel();
		}
	}

	@Inject(method = "getAttackDamageBonus", at = @At("HEAD"), cancellable = true)
	private void continental$customIceHammerBonus(Entity target, float baseAmount, DamageSource source, CallbackInfoReturnable<Float> cir) {
		if (source.getEntity() instanceof ServerPlayer attacker
			&& ContinentalItems.ICE_HAMMER.equals(ContinentalItems.getId(attacker.getMainHandItem()))) {
			cir.setReturnValue(ContinentalCombat.getIceHammerBonus(attacker, baseAmount));
		}
	}
}

package com.earthsmp.continental.mixin;

import com.earthsmp.continental.ContinentalCombat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackUseMixin {
	@Inject(method = "use", at = @At("HEAD"), cancellable = true)
	private void continental$onUse(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		if (!level.isClientSide() && player instanceof ServerPlayer sp) {
			InteractionResult result = ContinentalCombat.handleRightClick(sp, (ItemStack) (Object) this, hand);
			if (result != null) {
				cir.setReturnValue(result);
			}
		}
	}
}

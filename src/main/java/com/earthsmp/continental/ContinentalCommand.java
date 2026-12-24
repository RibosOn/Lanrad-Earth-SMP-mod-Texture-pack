package com.earthsmp.continental;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class ContinentalCommand {
	private ContinentalCommand() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		RequiredArgumentBuilder<CommandSourceStack, EntitySelector> targetArg = Commands.argument("target", EntityArgument.player());
		for (String itemId : ContinentalItems.ALL_IDS) {
			targetArg.then(Commands.literal(itemId).executes(ctx -> {
				ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
				ItemStack stack = ContinentalItems.create(itemId, ctx.getSource().getServer());
				if (stack.isEmpty()) {
					ctx.getSource().sendFailure(Component.literal("Unknown continental item: " + itemId));
					return 0;
				}
				if (!target.getInventory().add(stack)) {
					target.level().addFreshEntity(new ItemEntity(target.level(), target.getX(), target.getY(), target.getZ(), stack));
				}
				ctx.getSource().sendSuccess(() -> Component.literal("Gave " + itemId + " to " + target.getName().getString())
					.withStyle(ChatFormatting.GREEN), true);
				return 1;
			}));
		}

		dispatcher.register(Commands.literal("continental")
			.requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
			.then(Commands.literal("list")
				.executes(ctx -> {
					ctx.getSource().sendSuccess(() -> Component.literal("Continental Items: " + String.join(", ", ContinentalItems.ALL_IDS))
						.withStyle(ChatFormatting.GOLD), false);
					return 1;
				}))
			.then(Commands.literal("give").then(targetArg)));
	}
}

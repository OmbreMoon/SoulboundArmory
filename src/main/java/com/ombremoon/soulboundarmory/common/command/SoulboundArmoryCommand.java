package com.ombremoon.soulboundarmory.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatCategory;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.server.command.EnumArgument;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class SoulboundArmoryCommand {
    private static final String ITEM = "item";
    private static final String STATISTIC = "statistic";
    private static final String VALUE = "value";
    private static final String CATEGORY = "category";
    private static final String PLAYERS = "players";

    private static final DynamicCommandExceptionType noItemException = new DynamicCommandExceptionType(player -> Component.translatable("command.soulboundarmory.no_item", ((Player) player).getName()));
    private static final Predicate<CommandSourceStack> isPrivileged = source -> source.hasPermission(2);

    public SoulboundArmoryCommand(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext ctx) {
        dispatcher.register(
                literal("sa")
                        .then(literal("get")
                                .then(argument(ITEM, itemComponents(ctx))
                                        .then(argument(STATISTIC, statisticTypes()).executes(context -> get(context, false))
                                                .then(argument(PLAYERS, EntityArgument.players()).requires(isPrivileged).executes(context -> get(context, true))))))
                        .then(literal("add").requires(isPrivileged)
                                .then(argument(ITEM, itemComponents(ctx))
                                        .then(argument(STATISTIC, statisticTypes())
                                                .then(argument(VALUE, doubleArg()).executes(context -> add(context, false))
                                                        .then(argument(PLAYERS, EntityArgument.players()).executes(context -> add(context, true)))))))
                        .then(literal("set").requires(isPrivileged)
                                .then(argument(ITEM, itemComponents(ctx))
                                        .then(argument(STATISTIC, statisticTypes())
                                                .then(argument(VALUE, doubleArg()).executes(context -> set(context, false))
                                                        .then(argument(PLAYERS, EntityArgument.players()).executes(context -> set(context, true)))))))
                        .then(literal("reset").requires(isPrivileged).executes(context -> reset(context, false, false, false))
                                .then(argument(ITEM, itemComponents(ctx)).executes(context -> reset(context, true, false, false))
                                        .then(argument(CATEGORY, statisticCategories()).executes(context -> reset(context, true, false, true))
                                                .then(argument(PLAYERS, EntityArgument.players()).executes(context -> reset(context, true, true, true))))
                                        .then(argument(PLAYERS, EntityArgument.players()).executes(context -> reset(context, true, true, false)))))
        );
    }

    private ResourceArgument<Item> itemComponents(CommandBuildContext ctx) {
        return ResourceArgument.resource(ctx, Registries.ITEM);
    }
    /*

    private ResourceArgument<ItemComponentType<?>> itemComponents(CommandBuildContext ctx) {
        return ResourceArgument.resource(ctx, SBAComponentTypes.COMPONENT_TYPES_KEY);
    }*/

    private EnumArgument<StatisticType> statisticTypes() {
        return EnumArgument.enumArgument(StatisticType.class);
    }

    private EnumArgument<StatCategory> statisticCategories() {
        return EnumArgument.enumArgument(StatCategory.class);
    }

    private int add(CommandContext<CommandSourceStack> context, boolean hasPlayerArgument) throws CommandSyntaxException {
        var players = players(context, hasPlayerArgument);
        var types = componentTypes(context);

        for (var player : players) {
            for (var statistic : StatisticType.values()) {
                components(player, types).forEach(item -> item.add(statistic, DoubleArgumentType.getDouble(context, VALUE)));
            }
        }

        return players.size();
    }

    private int get(CommandContext<CommandSourceStack> context, boolean hasPlayerArgument) throws CommandSyntaxException {
        var players = players(context, hasPlayerArgument);
        var types = componentTypes(context);

        players.forEach(player -> {
            try {
                components(player, types).forEach(item -> {
                    context.getSource().sendSuccess(() -> item.name().copy().withStyle(style -> style
                            .withBold(true)
                            .withUnderlined(true)
                            .withColor(ChatFormatting.DARK_RED)
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(item.stack())))
                    ), false);
                    Arrays.stream(StatisticType.values()).forEach(statistic -> context.getSource().sendSuccess(() -> item.format(statistic), false));
                });
            } catch (CommandSyntaxException e) {
                throw new RuntimeException(e);
            }
        });

        return players.size();
    }

    private int set(CommandContext<CommandSourceStack> context, boolean hasPlayerArgument) throws CommandSyntaxException {
        var players = players(context, hasPlayerArgument);
        var types = componentTypes(context);

        for (var player : players) {
            for (var statistic : StatisticType.values()) {
                components(player, types).forEach(item -> item.set(statistic, DoubleArgumentType.getDouble(context, VALUE)));
            }
        }

        return players.size();
    }

    private int reset(CommandContext<CommandSourceStack> context, boolean hasItemArgument, boolean hasPlayerArgument, boolean hasCategoryArgument) throws CommandSyntaxException {
        var players = players(context, hasPlayerArgument);

        if (hasItemArgument) {
            var types = componentTypes(context);

            for (var player : players) {
                components(player, types).forEach(item -> {
                    if (hasCategoryArgument) {
                        for (var category : StatCategory.values()) {
                            item.reset(category);
                        }
                    } else {
                        item.reset();
                    }
                });
            }
        } else {
            players.forEach(player -> SoulboundCapabilityProvider.get(player).components().forEach(ItemComponent::reset));
        }

        return players.size();
    }

    private Set<ItemComponentType<?>> componentTypes(CommandContext<CommandSourceStack> context) {
//        return get(context, ITEM);
        return SBAComponentTypes.COMPONENT_TYPES.getEntries().stream().map(RegistryObject::get).collect(Collectors.toSet());
    }

    private Set<StatisticType> statistics(CommandContext<CommandSourceStack> context) {
        return get(context, STATISTIC);
    }

    private Collection<ServerPlayer> players(CommandContext<CommandSourceStack> context, boolean hasPlayerArgument) throws CommandSyntaxException {
        return hasPlayerArgument ? EntityArgument.getPlayers(context, PLAYERS) : List.of(player(context));
    }

    private ServerPlayer player(CommandContext<CommandSourceStack> context) {
        return (ServerPlayer) context.getSource().getEntity();
    }

    private ItemComponent<?> item(Player player) throws CommandSyntaxException {
        return ItemComponent.fromHands(player).orElseThrow(() -> noItemException.create(player));
    }

    private Stream<ItemComponent<?>> components(Player player, Collection<ItemComponentType<?>> types) throws CommandSyntaxException {
        return types.isEmpty() ? Stream.of(item(player)) : types.stream().map(type -> type.of(player));
    }

    private <T> Set<T> get(CommandContext<?> context, String name) {
        return context.getArgument(name, Set.class);
    }
}

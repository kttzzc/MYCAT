package com.mycat.mycat.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mycat.mycat.data.CatgirlData;
import com.mycat.mycat.logic.CatgirlManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class MyCatCommands {
    private MyCatCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("mycat")
                .then(Commands.literal("bind")
                        .then(Commands.argument("master", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer cat = ctx.getSource().getPlayerOrException();
                                    ServerPlayer master = EntityArgument.getPlayer(ctx, "master");
                                    return CatgirlManager.bindVoluntary(cat, master) ? 1 : 0;
                                })))
                .then(Commands.literal("forcebind")
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    return CatgirlManager.forceBind(master, cat) ? 1 : 0;
                                })))
                .then(Commands.literal("unbind")
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    return CatgirlManager.unbind(master, cat) ? 1 : 0;
                                })))
                .then(Commands.literal("freeze")
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    return CatgirlManager.setFrozen(master, cat, true) ? 1 : 0;
                                })))
                .then(Commands.literal("unfreeze")
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    return CatgirlManager.setFrozen(master, cat, false) ? 1 : 0;
                                })))
                .then(Commands.literal("sit")
                        .executes(ctx -> {
                            ServerPlayer cat = ctx.getSource().getPlayerOrException();
                            return CatgirlManager.setSelfSitting(cat, true) ? 1 : 0;
                        })
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    return CatgirlManager.setSittingByMaster(master, cat, true) ? 1 : 0;
                                })))
                .then(Commands.literal("stand")
                        .executes(ctx -> {
                            ServerPlayer cat = ctx.getSource().getPlayerOrException();
                            return CatgirlManager.setSelfSitting(cat, false) ? 1 : 0;
                        })
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    return CatgirlManager.setSittingByMaster(master, cat, false) ? 1 : 0;
                                })))
                .then(Commands.literal("summon")
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    return CatgirlManager.summonCatToMaster(master, cat) ? 1 : 0;
                                })))
                .then(Commands.literal("tp")
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    return CatgirlManager.teleportMasterToCat(master, cat) ? 1 : 0;
                                })))
                .then(Commands.literal("pat")
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    return CatgirlManager.performHeadpat(master, cat) ? 1 : 0;
                                })))
                .then(Commands.literal("hug")
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    return CatgirlManager.performHug(master, cat) ? 1 : 0;
                                })))
                .then(Commands.literal("color")
                        .then(Commands.argument("variant", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    builder.suggest("white");
                                    builder.suggest("orange");
                                    builder.suggest("black");
                                    builder.suggest("pink");
                                    builder.suggest("calico");
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String arg = StringArgumentType.getString(ctx, "variant");
                                    int variant = CatgirlData.variantFromName(arg);
                                    if (variant < 0) {
                                        player.displayClientMessage(Component.translatable("message.mycat.invalid_color"), false);
                                        return 0;
                                    }
                                    return CatgirlManager.setColorVariant(player, variant) ? 1 : 0;
                                })))
                .then(Commands.literal("cure")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            return CatgirlManager.cureCatgirl(player, false) ? 1 : 0;
                        })
                        .then(Commands.argument("catgirl", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer master = ctx.getSource().getPlayerOrException();
                                    ServerPlayer cat = EntityArgument.getPlayer(ctx, "catgirl");
                                    CatgirlData data = CatgirlManager.getData(cat);
                                    if (!data.isMaster(master.getUUID())) {
                                        master.displayClientMessage(Component.translatable("message.mycat.not_your_catgirl", cat.getDisplayName()), false);
                                        return 0;
                                    }
                                    return CatgirlManager.cureCatgirl(cat, true) ? 1 : 0;
                                })))
                .then(Commands.literal("status")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            CatgirlData data = CatgirlManager.getData(player);
                            if (!data.catgirl()) {
                                player.displayClientMessage(Component.translatable("message.mycat.status_normal"), false);
                            } else {
                                Component masterText = data.hasMaster()
                                        ? Component.literal(data.masterName())
                                        : Component.translatable("message.mycat.status_no_master");
                                Component frozenText = Component.translatable(
                                        data.frozen() ? "message.mycat.status_frozen"
                                                : (data.sitting() ? "message.mycat.status_sitting" : "message.mycat.status_free")
                                );
                                Component colorText = Component.translatable("mycat.color." + CatgirlData.variantName(data.colorVariant()));
                                player.displayClientMessage(
                                        Component.translatable("message.mycat.status_catgirl", masterText, frozenText, colorText),
                                        false
                                );
                            }
                            return 1;
                        }))
        );
    }
}

package com.roomserver.war.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.roomserver.war.data.TeamData;
import com.roomserver.war.manager.TeamManager;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class TeamCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("team")

                // /team create <name>
                .then(CommandManager.literal("create")
                        .then(CommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayer();
                                    if (player == null) return 0;
                                    String name = StringArgumentType.getString(ctx, "name");

                                    TeamData team = TeamManager.getInstance().createTeam(name, player.getUuid());
                                    if (team == null) {
                                        player.sendMessage(Text.literal("§cチームを作成できませんでした。既に所属チームがあるか、同名チームが存在します。"));
                                        return 0;
                                    }
                                    player.sendMessage(Text.literal("§aチーム「" + name + "」を作成しました！"));
                                    return 1;
                                })))

                // /team invite <player>
                .then(CommandManager.literal("invite")
                        .then(CommandManager.argument("player", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayer();
                                    if (player == null) return 0;
                                    String targetName = StringArgumentType.getString(ctx, "player");

                                    ServerPlayerEntity target = ctx.getSource().getServer()
                                            .getPlayerManager().getPlayer(targetName);
                                    if (target == null) {
                                        player.sendMessage(Text.literal("§cプレイヤーが見つかりません。オンラインのプレイヤーのみ招待できます。"));
                                        return 0;
                                    }

                                    boolean success = TeamManager.getInstance().invitePlayer(player.getUuid(), target.getUuid());
                                    if (!success) {
                                        player.sendMessage(Text.literal("§c招待できませんでした。リーダーでないか、相手は既にチームに所属しています。"));
                                        return 0;
                                    }
                                    player.sendMessage(Text.literal("§a" + targetName + " を招待しました！"));
                                    target.sendMessage(Text.literal("§e" + player.getName().getString() + " のチームに招待されました！参加するには /team join <name> を使ってください。"));
                                    return 1;
                                })))

                // /team join <name>
                .then(CommandManager.literal("join")
                        .then(CommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayer();
                                    if (player == null) return 0;
                                    String name = StringArgumentType.getString(ctx, "name");

                                    boolean success = TeamManager.getInstance().joinTeam(name, player.getUuid());
                                    if (!success) {
                                        player.sendMessage(Text.literal("§c参加できませんでした。招待されていないか、チームが存在しません。"));
                                        return 0;
                                    }
                                    player.sendMessage(Text.literal("§aチーム「" + name + "」に参加しました！"));
                                    return 1;
                                })))

                // /team leave
                .then(CommandManager.literal("leave")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayer();
                            if (player == null) return 0;

                            boolean success = TeamManager.getInstance().leaveTeam(player.getUuid());
                            if (!success) {
                                player.sendMessage(Text.literal("§cチームを脱退できませんでした。リーダーの場合は /team disband を使ってください。"));
                                return 0;
                            }
                            player.sendMessage(Text.literal("§aチームを脱退しました。"));
                            return 1;
                        }))

                // /team disband
                .then(CommandManager.literal("disband")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayer();
                            if (player == null) return 0;

                            boolean success = TeamManager.getInstance().disbandTeam(player.getUuid());
                            if (!success) {
                                player.sendMessage(Text.literal("§c解散できませんでした。リーダーのみ解散できます。"));
                                return 0;
                            }
                            player.sendMessage(Text.literal("§aチームを解散しました。"));
                            return 1;
                        }))
        );
    }
}
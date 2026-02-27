package com.roomserver.war.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.roomserver.war.data.WarData;
import com.roomserver.war.data.WarStatus;
import com.roomserver.war.discord.DiscordWebhook;
import com.roomserver.war.manager.TeamManager;
import com.roomserver.war.manager.WarManager;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;

public class WarCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("war")

                // /war accept <war_id>
                .then(CommandManager.literal("accept")
                        .then(CommandManager.argument("war_id", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayer();
                                    if (player == null) return 0;
                                    String warId = StringArgumentType.getString(ctx, "war_id");

                                    WarData war = WarManager.getInstance().getWar(warId);
                                    if (war == null) {
                                        player.sendMessage(Text.literal("§c指定されたIDの宣戦布告が見つかりません。"));
                                        return 0;
                                    }

                                    String playerId = getIdFor(player);
                                    if (!war.getDefenderId().equals(playerId)) {
                                        player.sendMessage(Text.literal("§cあなたはこの宣戦布告の対象ではありません。"));
                                        return 0;
                                    }

                                    boolean success = WarManager.getInstance().acceptWar(warId);
                                    if (!success) {
                                        player.sendMessage(Text.literal("§c合意できませんでした。既に開始または終了しています。"));
                                        return 0;
                                    }
                                    player.sendMessage(Text.literal("§a宣戦布告（ID: " + warId + "）に合意しました。戦争開始！"));

                                    // Discord通知
                                    DiscordWebhook.sendWarAccepted(war);
                                    return 1;
                                })))

                // /war deny <war_id>
                .then(CommandManager.literal("deny")
                        .then(CommandManager.argument("war_id", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayer();
                                    if (player == null) return 0;
                                    String warId = StringArgumentType.getString(ctx, "war_id");

                                    WarData war = WarManager.getInstance().getWar(warId);
                                    boolean success = WarManager.getInstance().cancelWar(warId);
                                    if (!success) {
                                        player.sendMessage(Text.literal("§c拒否できませんでした。"));
                                        return 0;
                                    }
                                    player.sendMessage(Text.literal("§e宣戦布告（ID: " + warId + "）を拒否しました。"));

                                    // Discord通知
                                    if (war != null) DiscordWebhook.sendWarCancelled(war);
                                    return 1;
                                })))

                // /war cancel <war_id>
                .then(CommandManager.literal("cancel")
                        .then(CommandManager.argument("war_id", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayer();
                                    if (player == null) return 0;
                                    String warId = StringArgumentType.getString(ctx, "war_id");

                                    WarData war = WarManager.getInstance().getWar(warId);
                                    if (war == null) {
                                        player.sendMessage(Text.literal("§c指定されたIDの宣戦布告が見つかりません。"));
                                        return 0;
                                    }
                                    if (war.getStatus() != WarStatus.PENDING) {
                                        player.sendMessage(Text.literal("§c合意前の宣戦布告のみ取り消せます。"));
                                        return 0;
                                    }

                                    boolean success = WarManager.getInstance().cancelWar(warId);
                                    if (!success) {
                                        player.sendMessage(Text.literal("§c取り消しに失敗しました。"));
                                        return 0;
                                    }
                                    player.sendMessage(Text.literal("§e宣戦布告（ID: " + warId + "）を取り消しました。"));

                                    // Discord通知
                                    DiscordWebhook.sendWarCancelled(war);
                                    return 1;
                                })))

                // /war menu
                .then(CommandManager.literal("menu")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayer();
                            if (player == null) return 0;

                            String playerId = getIdFor(player);
                            List<WarData> wars = WarManager.getInstance().getWarsInvolving(playerId);

                            if (wars.isEmpty()) {
                                player.sendMessage(Text.literal("§e現在関与している宣戦布告はありません。"));
                                return 1;
                            }

                            player.sendMessage(Text.literal("§6=== あなたの宣戦布告一覧 ==="));
                            for (WarData war : wars) {
                                String status = switch (war.getStatus()) {
                                    case PENDING -> "§e合意待ち";
                                    case ACTIVE -> "§c戦争中";
                                    case ENDED -> "§7終了";
                                };
                                player.sendMessage(Text.literal(
                                        "§fID: §a" + war.getWarId() +
                                                " §f| 状態: " + status +
                                                " §f| PvP: " + (war.isPvpEnabled() ? "§cON" : "§7OFF") +
                                                " §f| 拠点破壊: " + (war.isBaseDestructionEnabled() ? "§cON" : "§7OFF")
                                ));
                            }
                            return 1;
                        }))

                // /war list（OP用）
                .then(CommandManager.literal("list")
                        .requires(src -> src.hasPermissionLevel(2))
                        .executes(ctx -> {
                            List<WarData> wars = WarManager.getInstance().getAllWars();
                            if (wars.isEmpty()) {
                                ctx.getSource().sendMessage(Text.literal("§e現在の宣戦布告はありません。"));
                                return 1;
                            }
                            ctx.getSource().sendMessage(Text.literal("§6=== 全宣戦布告一覧 ==="));
                            for (WarData war : wars) {
                                ctx.getSource().sendMessage(Text.literal(
                                        "§fID: §a" + war.getWarId() +
                                                " | 攻撃: " + war.getAttackerId() +
                                                " | 防衛: " + war.getDefenderId() +
                                                " | 状態: " + war.getStatus()
                                ));
                            }
                            return 1;
                        }))

                // /war force_end <war_id>（OP用）
                .then(CommandManager.literal("force_end")
                        .requires(src -> src.hasPermissionLevel(2))
                        .then(CommandManager.argument("war_id", StringArgumentType.word())
                                .executes(ctx -> {
                                    String warId = StringArgumentType.getString(ctx, "war_id");

                                    WarData war = WarManager.getInstance().getWar(warId);
                                    boolean success = WarManager.getInstance().forceEndWar(warId);
                                    if (!success) {
                                        ctx.getSource().sendMessage(Text.literal("§c強制終了に失敗しました。"));
                                        return 0;
                                    }
                                    ctx.getSource().sendMessage(Text.literal("§a宣戦布告（ID: " + warId + "）を強制終了しました。"));

                                    // Discord通知
                                    if (war != null) DiscordWebhook.sendWarForceEnded(war);
                                    return 1;
                                })))
        );
    }

    private static String getIdFor(ServerPlayerEntity player) {
        var team = TeamManager.getInstance().getTeamByPlayer(player.getUuid());
        return team != null ? team.getTeamId() : player.getUuid().toString();
    }
}
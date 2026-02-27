package com.roomserver.war.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.roomserver.war.data.WarData;
import com.roomserver.war.discord.DiscordWebhook;
import com.roomserver.war.manager.TeamManager;
import com.roomserver.war.manager.WarManager;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.time.LocalDateTime;

public class FukokuCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("fukoku")
                .then(CommandManager.argument("target", StringArgumentType.word())
                        .then(CommandManager.argument("pvp", BoolArgumentType.bool())
                                .then(CommandManager.argument("baseDestruction", BoolArgumentType.bool())
                                        .then(CommandManager.argument("note", StringArgumentType.greedyString())
                                                .executes(ctx -> execute(ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "target"),
                                                        BoolArgumentType.getBool(ctx, "pvp"),
                                                        BoolArgumentType.getBool(ctx, "baseDestruction"),
                                                        StringArgumentType.getString(ctx, "note"))))
                                        .executes(ctx -> execute(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "target"),
                                                BoolArgumentType.getBool(ctx, "pvp"),
                                                BoolArgumentType.getBool(ctx, "baseDestruction"),
                                                ""))))));
    }

    private static int execute(ServerCommandSource source, String targetName,
                               boolean pvp, boolean baseDestruction, String note) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;

        String attackerId = getIdFor(player);

        String defenderId = resolveTarget(source, targetName);
        if (defenderId == null) {
            player.sendMessage(Text.literal("§c対象が見つかりません: " + targetName));
            return 0;
        }

        if (attackerId.equals(defenderId)) {
            player.sendMessage(Text.literal("§c自分自身に宣戦布告することはできません。"));
            return 0;
        }

        WarData war = WarManager.getInstance().createWar(
                attackerId, defenderId, pvp, baseDestruction,
                LocalDateTime.now(), note
        );

        player.sendMessage(Text.literal("§6=== 宣戦布告を送信しました ==="));
        player.sendMessage(Text.literal("§fID: §a" + war.getWarId()));
        player.sendMessage(Text.literal("§f対象: §e" + targetName));
        player.sendMessage(Text.literal("§fPvP: " + (pvp ? "§cON" : "§7OFF")));
        player.sendMessage(Text.literal("§f拠点破壊: " + (baseDestruction ? "§cON" : "§7OFF")));
        if (!note.isEmpty()) {
            player.sendMessage(Text.literal("§f備考: §7" + note));
        }
        player.sendMessage(Text.literal("§e相手が /war accept " + war.getWarId() + " で合意すると戦争開始です。"));

        notifyDefender(source, targetName, war, player.getName().getString());

        // Discord通知
        DiscordWebhook.sendWarCreated(war, player.getName().getString(), targetName);

        return 1;
    }

    private static String resolveTarget(ServerCommandSource source, String targetName) {
        ServerPlayerEntity target = source.getServer().getPlayerManager().getPlayer(targetName);
        if (target != null) {
            var team = TeamManager.getInstance().getTeamByPlayer(target.getUuid());
            return team != null ? team.getTeamId() : target.getUuid().toString();
        }
        var team = TeamManager.getInstance().getTeamByName(targetName);
        if (team != null) return team.getTeamId();
        return null;
    }

    private static void notifyDefender(ServerCommandSource source, String targetName,
                                       WarData war, String attackerName) {
        ServerPlayerEntity target = source.getServer().getPlayerManager().getPlayer(targetName);
        if (target != null) {
            target.sendMessage(Text.literal("§c⚔ " + attackerName + " から宣戦布告が届きました！"));
            target.sendMessage(Text.literal("§fID: §a" + war.getWarId()));
            target.sendMessage(Text.literal("§fPvP: " + (war.isPvpEnabled() ? "§cON" : "§7OFF")));
            target.sendMessage(Text.literal("§f拠点破壊: " + (war.isBaseDestructionEnabled() ? "§cON" : "§7OFF")));
            target.sendMessage(Text.literal("§a合意: /war accept " + war.getWarId()));
            target.sendMessage(Text.literal("§c拒否: /war deny " + war.getWarId()));
        }
    }

    private static String getIdFor(ServerPlayerEntity player) {
        var team = TeamManager.getInstance().getTeamByPlayer(player.getUuid());
        return team != null ? team.getTeamId() : player.getUuid().toString();
    }
}
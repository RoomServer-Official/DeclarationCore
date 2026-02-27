package com.roomserver.war.event;

import com.roomserver.war.manager.TeamManager;
import com.roomserver.war.manager.WarManager;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import java.util.UUID;

public class WarEventHandler {

    public static void register() {
        // PvP制御
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (!(entity instanceof ServerPlayerEntity target)) return ActionResult.PASS;
            if (!(player instanceof ServerPlayerEntity attacker)) return ActionResult.PASS;

            String attackerId = getIdFor(attacker.getUuid());
            String defenderId = getIdFor(target.getUuid());

            if (!WarManager.getInstance().isAtWar(attackerId, defenderId)) {
                // 戦争状態でない場合はPvP禁止
                // ※なんでもありモードでは別途判定が必要
                return ActionResult.PASS; // 今は通す（モード判定は後で追加）
            }

            return ActionResult.PASS;
        });

        // ブロック破壊制御
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, entity) -> {
            if (world.isClient()) return true;
            // 拠点破壊の判定は後で追加
            return true;
        });
    }

    // プレイヤーのチームIDまたはUUID文字列を返す
    private static String getIdFor(UUID uuid) {
        var team = TeamManager.getInstance().getTeamByPlayer(uuid);
        return team != null ? team.getTeamId() : uuid.toString();
    }
}
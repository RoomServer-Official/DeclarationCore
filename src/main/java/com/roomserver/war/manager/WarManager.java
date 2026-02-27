package com.roomserver.war.manager;

import com.roomserver.war.data.WarData;
import com.roomserver.war.data.WarStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WarManager {

    private static final WarManager INSTANCE = new WarManager();
    private final List<WarData> wars = new ArrayList<>();

    private WarManager() {}

    public static WarManager getInstance() {
        return INSTANCE;
    }

    public WarData createWar(String attackerId, String defenderId,
                             boolean pvp, boolean baseDestruction,
                             LocalDateTime startAt, String note) {
        String warId = UUID.randomUUID().toString().substring(0, 8);
        WarData war = new WarData(warId, attackerId, defenderId, pvp, baseDestruction, startAt, note);
        wars.add(war);
        return war;
    }

    public WarData getWar(String warId) {
        return wars.stream()
                .filter(w -> w.getWarId().equals(warId))
                .findFirst()
                .orElse(null);
    }

    public List<WarData> getWarsInvolving(String id) {
        return wars.stream()
                .filter(w -> w.getAttackerId().equals(id) || w.getDefenderId().equals(id))
                .toList();
    }

    public boolean acceptWar(String warId) {
        WarData war = getWar(warId);
        if (war == null || war.getStatus() != WarStatus.PENDING) return false;
        war.setStatus(WarStatus.ACTIVE);
        return true;
    }

    public boolean cancelWar(String warId) {
        WarData war = getWar(warId);
        if (war == null || war.getStatus() == WarStatus.ENDED) return false;
        war.setStatus(WarStatus.ENDED);
        war.setEndedAt(LocalDateTime.now());
        return true;
    }

    public boolean forceEndWar(String warId) {
        return cancelWar(warId);
    }

    public boolean isAtWar(String id1, String id2) {
        return wars.stream().anyMatch(w ->
                w.getStatus() == WarStatus.ACTIVE &&
                        ((w.getAttackerId().equals(id1) && w.getDefenderId().equals(id2)) ||
                                (w.getAttackerId().equals(id2) && w.getDefenderId().equals(id1)))
        );
    }

    // DataManagerから直接アクセス用
    public List<WarData> getAllWars() {
        return wars;
    }

    // 全データクリア（再ロード用）
    public void clearAll() {
        wars.clear();
    }
}
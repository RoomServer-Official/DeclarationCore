package com.roomserver.war.data;

import java.time.LocalDateTime;

public class WarData {
    private final String warId;
    private final String attackerId;
    private final String defenderId;
    private final boolean pvpEnabled;
    private final boolean baseDestructionEnabled;
    private WarStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime startAt;
    private LocalDateTime endedAt;
    private final String note;

    public WarData(String warId, String attackerId, String defenderId,
                   boolean pvpEnabled, boolean baseDestructionEnabled,
                   LocalDateTime startAt, String note) {
        this.warId = warId;
        this.attackerId = attackerId;
        this.defenderId = defenderId;
        this.pvpEnabled = pvpEnabled;
        this.baseDestructionEnabled = baseDestructionEnabled;
        this.status = WarStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.startAt = startAt;
        this.note = note;
    }

    public String getWarId() { return warId; }
    public String getAttackerId() { return attackerId; }
    public String getDefenderId() { return defenderId; }
    public boolean isPvpEnabled() { return pvpEnabled; }
    public boolean isBaseDestructionEnabled() { return baseDestructionEnabled; }
    public WarStatus getStatus() { return status; }
    public void setStatus(WarStatus status) { this.status = status; }
    public LocalDateTime getStartAt() { return startAt; }
    public LocalDateTime getEndedAt() { return endedAt; }
    public void setEndedAt(LocalDateTime endedAt) { this.endedAt = endedAt; }
    public String getNote() { return note; }
}
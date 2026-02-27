package com.roomserver.war.data;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class TeamData {
    private final String teamId;
    private String name;
    private UUID leader;
    private final Set<UUID> members;
    private final Set<UUID> pendingInvites;

    public TeamData(String teamId, String name, UUID leader) {
        this.teamId = teamId;
        this.name = name;
        this.leader = leader;
        this.members = new HashSet<>();
        this.members.add(leader);
        this.pendingInvites = new HashSet<>();
    }

    public String getTeamId() { return teamId; }
    public String getName() { return name; }
    public UUID getLeader() { return leader; }
    public Set<UUID> getMembers() { return members; }
    public Set<UUID> getPendingInvites() { return pendingInvites; }

    public boolean isLeader(UUID uuid) { return leader.equals(uuid); }
    public boolean isMember(UUID uuid) { return members.contains(uuid); }

    public void addMember(UUID uuid) {
        members.add(uuid);
        pendingInvites.remove(uuid);
    }

    public void removeMember(UUID uuid) { members.remove(uuid); }

    public void addInvite(UUID uuid) { pendingInvites.add(uuid); }
    public boolean isInvited(UUID uuid) { return pendingInvites.contains(uuid); }
}
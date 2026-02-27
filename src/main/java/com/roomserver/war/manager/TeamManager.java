package com.roomserver.war.manager;

import com.roomserver.war.data.TeamData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TeamManager {

    private static final TeamManager INSTANCE = new TeamManager();
    private final List<TeamData> teams = new ArrayList<>();

    private TeamManager() {}

    public static TeamManager getInstance() {
        return INSTANCE;
    }

    public TeamData createTeam(String name, UUID leader) {
        if (getTeamByName(name) != null) return null;
        if (getTeamByPlayer(leader) != null) return null;
        String teamId = UUID.randomUUID().toString().substring(0, 8);
        TeamData team = new TeamData(teamId, name, leader);
        teams.add(team);
        return team;
    }

    public TeamData getTeamByName(String name) {
        return teams.stream()
                .filter(t -> t.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public TeamData getTeamByPlayer(UUID uuid) {
        return teams.stream()
                .filter(t -> t.isMember(uuid))
                .findFirst()
                .orElse(null);
    }

    public TeamData getTeamById(String teamId) {
        return teams.stream()
                .filter(t -> t.getTeamId().equals(teamId))
                .findFirst()
                .orElse(null);
    }

    public boolean invitePlayer(UUID leader, UUID target) {
        TeamData team = getTeamByPlayer(leader);
        if (team == null || !team.isLeader(leader)) return false;
        if (getTeamByPlayer(target) != null) return false;
        team.addInvite(target);
        return true;
    }

    public boolean joinTeam(String name, UUID player) {
        TeamData team = getTeamByName(name);
        if (team == null) return false;
        if (!team.isInvited(player)) return false;
        if (getTeamByPlayer(player) != null) return false;
        team.addMember(player);
        return true;
    }

    public boolean leaveTeam(UUID player) {
        TeamData team = getTeamByPlayer(player);
        if (team == null) return false;
        if (team.isLeader(player)) return false;
        team.removeMember(player);
        return true;
    }

    public boolean disbandTeam(UUID leader) {
        TeamData team = getTeamByPlayer(leader);
        if (team == null || !team.isLeader(leader)) return false;
        teams.remove(team);
        return true;
    }

    // DataManagerから直接アクセス用
    public List<TeamData> getAllTeams() {
        return teams;
    }

    // 全データクリア（再ロード用）
    public void clearAll() {
        teams.clear();
    }
}
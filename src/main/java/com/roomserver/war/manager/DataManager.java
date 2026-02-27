package com.roomserver.war.manager;

import com.google.gson.*;
import com.roomserver.war.data.TeamData;
import com.roomserver.war.data.WarData;
import com.roomserver.war.data.WarStatus;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.UUID;

public class DataManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DATA_DIR = FabricLoader.getInstance()
            .getGameDir().resolve("wardeclarationmod");
    private static final Path WAR_FILE = DATA_DIR.resolve("wars.json");
    private static final Path TEAM_FILE = DATA_DIR.resolve("teams.json");

    // 保存
    public static void saveAll() {
        try {
            Files.createDirectories(DATA_DIR);
            saveWars();
            saveTeams();
        } catch (IOException e) {
            System.err.println("[WarMod] データ保存に失敗: " + e.getMessage());
        }
    }

    // 読み込み
    public static void loadAll() {
        try {
            Files.createDirectories(DATA_DIR);
            loadWars();
            loadTeams();
        } catch (IOException e) {
            System.err.println("[WarMod] データ読み込みに失敗: " + e.getMessage());
        }
    }

    // 戦争データ保存
    private static void saveWars() throws IOException {
        JsonArray array = new JsonArray();
        for (WarData war : WarManager.getInstance().getAllWars()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("warId", war.getWarId());
            obj.addProperty("attackerId", war.getAttackerId());
            obj.addProperty("defenderId", war.getDefenderId());
            obj.addProperty("pvpEnabled", war.isPvpEnabled());
            obj.addProperty("baseDestructionEnabled", war.isBaseDestructionEnabled());
            obj.addProperty("status", war.getStatus().name());
            obj.addProperty("startAt", war.getStartAt() != null ? war.getStartAt().toString() : "");
            obj.addProperty("note", war.getNote() != null ? war.getNote() : "");
            array.add(obj);
        }
        writeFile(WAR_FILE, GSON.toJson(array));
    }

    // チームデータ保存
    private static void saveTeams() throws IOException {
        JsonArray array = new JsonArray();
        for (TeamData team : TeamManager.getInstance().getAllTeams()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("teamId", team.getTeamId());
            obj.addProperty("name", team.getName());
            obj.addProperty("leader", team.getLeader().toString());
            JsonArray members = new JsonArray();
            for (UUID member : team.getMembers()) {
                members.add(member.toString());
            }
            obj.add("members", members);
            array.add(obj);
        }
        writeFile(TEAM_FILE, GSON.toJson(array));
    }

    // 戦争データ読み込み
    private static void loadWars() throws IOException {
        if (!Files.exists(WAR_FILE)) return;
        String json = readFile(WAR_FILE);
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement el : array) {
            JsonObject obj = el.getAsJsonObject();
            String warId = obj.get("warId").getAsString();
            String attackerId = obj.get("attackerId").getAsString();
            String defenderId = obj.get("defenderId").getAsString();
            boolean pvp = obj.get("pvpEnabled").getAsBoolean();
            boolean base = obj.get("baseDestructionEnabled").getAsBoolean();
            WarStatus status = WarStatus.valueOf(obj.get("status").getAsString());
            String startAtStr = obj.get("startAt").getAsString();
            LocalDateTime startAt = startAtStr.isEmpty() ? LocalDateTime.now() : LocalDateTime.parse(startAtStr);
            String note = obj.get("note").getAsString();

            WarData war = new WarData(warId, attackerId, defenderId, pvp, base, startAt, note);
            war.setStatus(status);
            WarManager.getInstance().getAllWars().add(war);
        }
    }

    // チームデータ読み込み
    private static void loadTeams() throws IOException {
        if (!Files.exists(TEAM_FILE)) return;
        String json = readFile(TEAM_FILE);
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement el : array) {
            JsonObject obj = el.getAsJsonObject();
            String teamId = obj.get("teamId").getAsString();
            String name = obj.get("name").getAsString();
            UUID leader = UUID.fromString(obj.get("leader").getAsString());

            TeamData team = new TeamData(teamId, name, leader);
            for (JsonElement memberEl : obj.get("members").getAsJsonArray()) {
                UUID member = UUID.fromString(memberEl.getAsString());
                if (!member.equals(leader)) {
                    team.addMember(member);
                }
            }
            TeamManager.getInstance().getAllTeams().add(team);
        }
    }

    private static void writeFile(Path path, String content) throws IOException {
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }

    private static String readFile(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }
}
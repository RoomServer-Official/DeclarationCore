package com.roomserver.war.discord;

import com.roomserver.war.data.WarData;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class DiscordWebhook {

    // ここにDiscordのWebhook URLを設定してください
    private static String WEBHOOK_URL = "";

    public static void setWebhookUrl(String url) {
        WEBHOOK_URL = url;
    }

    // 宣戦布告作成時
    public static void sendWarCreated(WarData war, String attackerName, String defenderName) {
        String message = buildMessage(
                "⚔ 宣戦布告",
                "宣戦側: " + attackerName + "\n" +
                        "対象: " + defenderName + "\n" +
                        "PvP: " + (war.isPvpEnabled() ? "ON" : "OFF") + "\n" +
                        "拠点破壊: " + (war.isBaseDestructionEnabled() ? "ON" : "OFF") + "\n" +
                        "状態: 合意待ち (PENDING)\n" +
                        "ID: " + war.getWarId() +
                        (war.getNote() != null && !war.getNote().isEmpty() ? "\n備考: " + war.getNote() : "")
        );
        send(message);
    }

    // 合意成立時
    public static void sendWarAccepted(WarData war) {
        String message = buildMessage(
                "✅ 宣戦布告 合意成立",
                "ID: " + war.getWarId() + "\n" +
                        "状態: 戦争中 (ACTIVE)"
        );
        send(message);
    }

    // 取り消し・拒否時
    public static void sendWarCancelled(WarData war) {
        String message = buildMessage(
                "❌ 宣戦布告 取り消し/拒否",
                "ID: " + war.getWarId() + "\n" +
                        "状態: 終了 (ENDED)"
        );
        send(message);
    }

    // 強制終了時
    public static void sendWarForceEnded(WarData war) {
        String message = buildMessage(
                "🛑 宣戦布告 強制終了",
                "ID: " + war.getWarId() + "\n" +
                        "状態: 終了 (ENDED)"
        );
        send(message);
    }

    // メッセージ構築
    private static String buildMessage(String title, String content) {
        String escaped = content
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
        return "{\"content\": \"**" + title + "**\\n" + escaped + "\"}";
    }

    // Webhookに送信
    private static void send(String jsonPayload) {
        if (WEBHOOK_URL == null || WEBHOOK_URL.isEmpty()) return;

        // 別スレッドで送信（サーバー処理をブロックしないため）
        new Thread(() -> {
            try {
                URL url = new URL(WEBHOOK_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonPayload.getBytes(StandardCharsets.UTF_8));
                }

                conn.getResponseCode(); // 送信実行
                conn.disconnect();
            } catch (Exception e) {
                System.err.println("[WarMod] Discord通知の送信に失敗: " + e.getMessage());
            }
        }).start();
    }
}
package com.examsmp.chatbridge;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class ExamSMPChatBridge extends JavaPlugin implements Listener {
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    private String webhookUrl;
    private boolean chatEnabled;
    private boolean showSkin;
    private boolean disableMentions;
    private String serverLabel;
    private int maxMessageLength;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        getServer().getPluginManager().registerEvents(this, this);

        if (!chatEnabled) {
            getLogger().warning("Chat relay is disabled in config.yml.");
        } else if (!isValidWebhook(webhookUrl)) {
            getLogger().warning("Set a valid Discord webhook URL in plugins/ExamSMPChatBridge/config.yml");
        } else {
            getLogger().info("Minecraft -> Discord chat relay enabled.");
            getLogger().info("Discord -> Minecraft relay is not implemented (one-way only).");
        }
    }

    private void loadSettings() {
        reloadConfig();
        webhookUrl = getConfig().getString("webhook-url", "");
        chatEnabled = getConfig().getBoolean("chat.enabled", true);
        showSkin = getConfig().getBoolean("chat.show-player-skin", true);
        disableMentions = getConfig().getBoolean("chat.disable-mentions", true);
        serverLabel = getConfig().getString("chat.server-label", "EXAM SMP");
        maxMessageLength = Math.max(100, Math.min(1900,
                getConfig().getInt("chat.max-message-length", 1800)));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerChat(AsyncChatEvent event) {
        if (!chatEnabled || !isValidWebhook(webhookUrl)) return;

        Player player = event.getPlayer();
        String message = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();
        if (message.isEmpty()) return;

        if (message.length() > maxMessageLength) {
            message = message.substring(0, maxMessageLength) + "…";
        }

        String username = player.getName();
        String avatar = showSkin
                ? "https://mc-heads.net/avatar/" + player.getUniqueId() + "/64.png"
                : "";

        String prefix = (serverLabel == null || serverLabel.isBlank())
                ? "" : "[" + serverLabel + "] ";
        String content = prefix + message;

        StringBuilder json = new StringBuilder();
        json.append("{")
            .append("\"username\":\"").append(jsonEscape(username)).append("\",")
            .append("\"content\":\"").append(jsonEscape(content)).append("\"");

        if (!avatar.isBlank()) {
            json.append(",\"avatar_url\":\"").append(jsonEscape(avatar)).append("\"");
        }
        if (disableMentions) {
            json.append(",\"allowed_mentions\":{\"parse\":[]}");
        }
        json.append("}");

        sendWebhook(json.toString(), username);
    }

    private void sendWebhook(String json, String playerName) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(webhookUrl))
                    .timeout(Duration.ofSeconds(12))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                    .build();

            CompletableFuture<HttpResponse<String>> future =
                    http.sendAsync(request, HttpResponse.BodyHandlers.ofString());
            future.thenAccept(response -> {
                int status = response.statusCode();
                if (status < 200 || status >= 300) {
                    getLogger().warning("Discord webhook returned HTTP " + status
                            + " while sending chat from " + playerName + ".");
                }
            }).exceptionally(error -> {
                getLogger().warning("Could not send chat to Discord: " + error.getMessage());
                return null;
            });
        } catch (IllegalArgumentException ex) {
            getLogger().warning("Invalid Discord webhook URL in config.yml.");
        }
    }

    private boolean isValidWebhook(String url) {
        return url != null
                && url.startsWith("https://discord.com/api/webhooks/")
                && !url.contains("PASTE_DISCORD_WEBHOOK_URL_HERE");
    }

    private String jsonEscape(String input) {
        StringBuilder out = new StringBuilder(input.length() + 16);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
                }
            }
        }
        return out.toString();
    }
}

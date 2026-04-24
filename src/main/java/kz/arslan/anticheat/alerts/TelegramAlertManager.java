package kz.arslan.anticheat.alerts;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class TelegramAlertManager {

    private final JavaPlugin plugin;

    public TelegramAlertManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void sendAlert(Player player, String checkName, String details, int vl) {
        sendRawAlert(player.getName(), checkName, details, vl);
    }

    public void sendRawAlert(String playerName, String checkName, String details, int vl) {
        boolean enabled = plugin.getConfig().getBoolean("telegram.enabled", false);

        if (!enabled) {
            plugin.getLogger().warning("Telegram alerts are disabled in config.yml");
            return;
        }

        String webhookUrl = plugin.getConfig().getString(
                "telegram.webhook-url",
                "http://127.0.0.1:5000/alert"
        );

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                String json = "{"
                        + "\"player\":\"" + escape(playerName) + "\","
                        + "\"check\":\"" + escape(checkName) + "\","
                        + "\"details\":\"" + escape(details) + "\","
                        + "\"vl\":" + vl
                        + "}";

                URL url = new URL(webhookUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                connection.setDoOutput(true);
                connection.setConnectTimeout(3000);
                connection.setReadTimeout(3000);

                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = json.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                int status = connection.getResponseCode();

                if (status < 200 || status >= 300) {
                    plugin.getLogger().warning("Telegram alert failed. HTTP status: " + status);
                } else {
                    plugin.getLogger().info("Telegram alert sent successfully.");
                }

                connection.disconnect();

            } catch (Exception e) {
                plugin.getLogger().warning("Telegram alert error: " + e.getMessage());
            }
        });
    }

    private String escape(String text) {
        if (text == null) return "";

        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ")
                .replace("\r", " ");
    }
}

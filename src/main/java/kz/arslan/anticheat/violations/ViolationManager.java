package kz.arslan.anticheat.violations;

import kz.arslan.anticheat.alerts.TelegramAlertManager;
import kz.arslan.anticheat.banwave.BanWaveManager;
import kz.arslan.anticheat.database.DatabaseManager;
import kz.arslan.anticheat.setback.SetbackManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ViolationManager {

    private final JavaPlugin plugin;
    private final SetbackManager setbackManager;
    private final BanWaveManager banWaveManager;
    private final TelegramAlertManager telegramAlertManager;
    private final DatabaseManager databaseManager;
    private final Map<UUID, Integer> violations = new HashMap<>();

    public ViolationManager(
            JavaPlugin plugin,
            SetbackManager setbackManager,
            BanWaveManager banWaveManager,
            TelegramAlertManager telegramAlertManager,
            DatabaseManager databaseManager
    ) {
        this.plugin = plugin;
        this.setbackManager = setbackManager;
        this.banWaveManager = banWaveManager;
        this.telegramAlertManager = telegramAlertManager;
        this.databaseManager = databaseManager;
    }

    public void flag(Player player, String checkName, String details) {
        UUID uuid = player.getUniqueId();

        int current = violations.getOrDefault(uuid, 0) + 1;
        violations.put(uuid, current);

        String prefix = plugin.getConfig().getString("settings.prefix", "§c[ArslanAC]");

        boolean alertAdmins = plugin.getConfig().getBoolean("settings.alert-admins", true);
        boolean kickEnabled = plugin.getConfig().getBoolean("settings.kick-enabled", true);
        boolean logToFile = plugin.getConfig().getBoolean("settings.log-to-file", true);
        boolean setbackEnabled = plugin.getConfig().getBoolean("settings.setback-enabled", true);

        boolean banWaveEnabled = plugin.getConfig().getBoolean("settings.banwave-enabled", true);
        int kickViolations = plugin.getConfig().getInt("settings.kick-violations", 5);
        int banWaveViolations = plugin.getConfig().getInt("settings.banwave-violations", 10);

        String message = prefix + " §f" + player.getName()
                + " §7-> §e" + checkName
                + " §7| §f" + details
                + " §7| VL: §c" + current;

        Bukkit.getConsoleSender().sendMessage(message);

        if (alertAdmins) {
            Bukkit.getOnlinePlayers().stream()
                    .filter(p -> p.hasPermission("arslanac.alerts"))
                    .forEach(p -> p.sendMessage(message));
        }

        if (logToFile) {
            writeLog(player, checkName, details, current);
        }

        databaseManager.logViolation(player, checkName, details, current);
        telegramAlertManager.sendAlert(player, checkName, details, current);

        if (setbackEnabled && isMovementCheck(checkName)) {
            setbackManager.setback(player);
        }

        if (banWaveEnabled && current >= banWaveViolations) {
            if (!banWaveManager.isQueued(player)) {
                banWaveManager.add(player, checkName + " | " + details);
                Bukkit.broadcast(prefix + " §c" + player.getName() + " добавлен в BanWave queue.", "arslanac.alerts");
            }
        }

        if (kickEnabled && current >= kickViolations) {
            player.kickPlayer("§cВы были кикнуты античитом\n§7Причина: " + checkName);
            violations.put(uuid, 0);
        }
    }

    private boolean isMovementCheck(String checkName) {
        return checkName.equalsIgnoreCase("Speed")
                || checkName.equalsIgnoreCase("Fly")
                || checkName.equalsIgnoreCase("NoFall");
    }

    public void reduce(Player player) {
        UUID uuid = player.getUniqueId();
        int current = violations.getOrDefault(uuid, 0);

        if (current > 0) {
            violations.put(uuid, current - 1);
        }
    }

    public int getViolations(Player player) {
        return violations.getOrDefault(player.getUniqueId(), 0);
    }

    public void reset(Player player) {
        violations.remove(player.getUniqueId());
    }

    private void writeLog(Player player, String checkName, String details, int vl) {
        try {
            File folder = plugin.getDataFolder();

            if (!folder.exists()) {
                folder.mkdirs();
            }

            File logFile = new File(folder, "violations.log");
            FileWriter writer = new FileWriter(logFile, true);

            writer.write(
                    "[" + LocalDateTime.now() + "] "
                            + "player=" + player.getName()
                            + " uuid=" + player.getUniqueId()
                            + " check=" + checkName
                            + " details=\"" + details + "\""
                            + " vl=" + vl
                            + System.lineSeparator()
            );

            writer.close();

        } catch (IOException e) {
            plugin.getLogger().warning("Не удалось записать violations.log: " + e.getMessage());
        }
    }
}

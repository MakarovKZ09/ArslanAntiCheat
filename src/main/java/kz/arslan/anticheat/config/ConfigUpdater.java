package kz.arslan.anticheat.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfigUpdater {

    private final JavaPlugin plugin;

    public ConfigUpdater(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void update() {
        FileConfiguration config = plugin.getConfig();

        addDefault(config, "settings.prefix", "§c[ArslanAC]");
        addDefault(config, "settings.kick-enabled", true);
        addDefault(config, "settings.kick-violations", 5);
        addDefault(config, "settings.alert-admins", true);
        addDefault(config, "settings.log-to-file", true);
        addDefault(config, "settings.setback-enabled", true);
        addDefault(config, "settings.banwave-enabled", true);
        addDefault(config, "settings.banwave-violations", 10);

        addDefault(config, "telegram.enabled", true);
        addDefault(config, "telegram.webhook-url", "http://127.0.0.1:5000/alert");

        addDefault(config, "checks.speed.enabled", true);
        addDefault(config, "checks.speed.max-walk", 0.32);
        addDefault(config, "checks.speed.max-sprint", 0.42);

        addDefault(config, "checks.fly.enabled", true);
        addDefault(config, "checks.fly.max-air-ticks", 25);

        addDefault(config, "checks.autoclicker.enabled", true);
        addDefault(config, "checks.autoclicker.max-cps", 16);

        addDefault(config, "checks.reach.enabled", true);
        addDefault(config, "checks.reach.max-reach", 3.35);

        addDefault(config, "checks.nofall.enabled", true);
        addDefault(config, "checks.nofall.min-fall-distance", 5.0);

        addDefault(config, "checks.killaura.enabled", true);
        addDefault(config, "checks.killaura.min-hit-delay-ms", 80);
        addDefault(config, "checks.killaura.max-suspicious-hits", 4);
        addDefault(config, "checks.killaura.max-angle", 75.0);

        addDefault(config, "checks.xray.enabled", true);
        addDefault(config, "checks.xray.window-seconds", 300);
        addDefault(config, "checks.xray.max-valuable-ores", 12);

        addDefault(config, "checks.scaffold.enabled", true);
        addDefault(config, "checks.scaffold.min-place-delay-ms", 90);
        addDefault(config, "checks.scaffold.max-suspicious-places", 5);
        addDefault(config, "checks.scaffold.max-down-distance", 1.8);

        addDefault(config, "checks.antibot.enabled", true);
        addDefault(config, "checks.antibot.ip-window-seconds", 60);
        addDefault(config, "checks.antibot.max-joins-per-ip", 3);
        addDefault(config, "checks.antibot.global-window-seconds", 30);
        addDefault(config, "checks.antibot.max-global-joins", 10);

        addDefault(config, "checks.timer.enabled", true);
        addDefault(config, "checks.timer.min-move-delay-ms", 35);
        addDefault(config, "checks.timer.max-fast-packets", 12);

        addDefault(config, "checks.antiknockback.enabled", true);
        addDefault(config, "checks.antiknockback.check-delay-ms", 450);
        addDefault(config, "checks.antiknockback.max-suspicious", 3);
        addDefault(config, "checks.antiknockback.min-movement", 0.15);

        config.options().copyDefaults(true);
        plugin.saveConfig();
    }

    private void addDefault(FileConfiguration config, String path, Object value) {
        if (!config.contains(path)) {
            config.set(path, value);
        }
    }
}

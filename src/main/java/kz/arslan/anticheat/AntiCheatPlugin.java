package kz.arslan.anticheat;

import kz.arslan.anticheat.alerts.TelegramAlertManager;
import kz.arslan.anticheat.banwave.BanWaveManager;
import kz.arslan.anticheat.checks.*;
import kz.arslan.anticheat.setback.SetbackManager;
import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;

public class AntiCheatPlugin extends JavaPlugin {

    private ViolationManager violationManager;
    private SetbackManager setbackManager;
    private BanWaveManager banWaveManager;
    private TelegramAlertManager telegramAlertManager;
    private long startTime;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.startTime = System.currentTimeMillis();

        this.setbackManager = new SetbackManager();
        this.banWaveManager = new BanWaveManager(this);
        this.telegramAlertManager = new TelegramAlertManager(this);
        this.violationManager = new ViolationManager(this, setbackManager, banWaveManager, telegramAlertManager);

        Bukkit.getPluginManager().registerEvents(new SpeedCheck(this, violationManager, setbackManager), this);
        Bukkit.getPluginManager().registerEvents(new FlyCheck(this, violationManager, setbackManager), this);
        Bukkit.getPluginManager().registerEvents(new AutoClickerCheck(this, violationManager), this);
        Bukkit.getPluginManager().registerEvents(new ReachCheck(this, violationManager), this);
        Bukkit.getPluginManager().registerEvents(new NoFallCheck(this, violationManager), this);
        Bukkit.getPluginManager().registerEvents(new KillAuraCheck(this, violationManager), this);
        Bukkit.getPluginManager().registerEvents(new XRayCheck(this, violationManager), this);
        Bukkit.getPluginManager().registerEvents(new ScaffoldCheck(this, violationManager), this);
        Bukkit.getPluginManager().registerEvents(new AntiBotCheck(this, violationManager), this);
        Bukkit.getPluginManager().registerEvents(new TimerCheck(this, violationManager), this);
        Bukkit.getPluginManager().registerEvents(new AntiKnockbackCheck(this, violationManager), this);

        getLogger().info("ArslanAntiCheat v2.1 enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ArslanAntiCheat disabled!");
    }

    public String prefix() {
        return getConfig().getString("settings.prefix", "§c[ArslanAC]");
    }

    private String onOff(boolean value) {
        return value ? "§aON" : "§cOFF";
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!command.getName().equalsIgnoreCase("ac")) {
            return false;
        }

        if (!sender.hasPermission("arslanac.admin")) {
            sender.sendMessage(prefix() + " §cНет прав.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§8§m--------------------------");
            sender.sendMessage(prefix() + " §fКоманды:");
            sender.sendMessage("§e/ac status §7- статус античита");
            sender.sendMessage("§e/ac reload §7- перезагрузить config.yml");
            sender.sendMessage("§e/ac vl <ник> §7- посмотреть VL");
            sender.sendMessage("§e/ac reset <ник> §7- сбросить VL");
            sender.sendMessage("§e/ac banwave list §7- список очереди банов");
            sender.sendMessage("§e/ac banwave execute §7- выполнить банвейв");
            sender.sendMessage("§e/ac banwave clear §7- очистить очередь");
            sender.sendMessage("§e/ac testalert §7- отправить тест в Telegram");
            sender.sendMessage("§e/ac checks §7- список включённых проверок");
            sender.sendMessage("§e/ac info §7- информация об античите");
            sender.sendMessage("§e/ac checks §7- список включённых проверок");
            sender.sendMessage("§e/ac info §7- информация об античите");
            sender.sendMessage("§8§m--------------------------");
            return true;
        }

        if (args[0].equalsIgnoreCase("status")) {
            boolean telegramEnabled = getConfig().getBoolean("telegram.enabled", false);

            sender.sendMessage(prefix() + " §aРаботает.");
            sender.sendMessage("§7Версия: §f2.3");
            sender.sendMessage("§7Checks: §fSpeed, Fly, AutoClicker, Reach, NoFall, KillAura, XRay, Scaffold, AntiBot, Timer, AntiKnockback");
            sender.sendMessage("§7Setback: §aEnabled");
            sender.sendMessage("§7BanWave queue: §c" + banWaveManager.size());
            sender.sendMessage("§7Telegram alerts: " + (telegramEnabled ? "§aEnabled" : "§cDisabled"));
            return true;
        }

        if (args[0].equalsIgnoreCase("testalert")) {
            telegramAlertManager.sendRawAlert(
                    sender.getName(),
                    "TestAlert",
                    "Проверка Telegram-интеграции из команды /ac testalert",
                    0
            );

            sender.sendMessage(prefix() + " §aТестовое Telegram-сообщение отправлено.");
            return true;
        }

        if (args[0].equalsIgnoreCase("checks")) {
            sender.sendMessage("§8§m--------------------------");
            sender.sendMessage(prefix() + " §fСостояние модулей:");
            sender.sendMessage("§7Speed: §f" + onOff(getConfig().getBoolean("checks.speed.enabled", true)));
            sender.sendMessage("§7Fly: §f" + onOff(getConfig().getBoolean("checks.fly.enabled", true)));
            sender.sendMessage("§7AutoClicker: §f" + onOff(getConfig().getBoolean("checks.autoclicker.enabled", true)));
            sender.sendMessage("§7Reach: §f" + onOff(getConfig().getBoolean("checks.reach.enabled", true)));
            sender.sendMessage("§7NoFall: §f" + onOff(getConfig().getBoolean("checks.nofall.enabled", true)));
            sender.sendMessage("§7KillAura: §f" + onOff(getConfig().getBoolean("checks.killaura.enabled", true)));
            sender.sendMessage("§7XRay: §f" + onOff(getConfig().getBoolean("checks.xray.enabled", true)));
            sender.sendMessage("§7Scaffold: §f" + onOff(getConfig().getBoolean("checks.scaffold.enabled", true)));
            sender.sendMessage("§7AntiBot: §f" + onOff(getConfig().getBoolean("checks.antibot.enabled", true)));
            sender.sendMessage("§7Timer: §f" + onOff(getConfig().getBoolean("checks.timer.enabled", true)));
            sender.sendMessage("§7AntiKnockback: §f" + onOff(getConfig().getBoolean("checks.antiknockback.enabled", true)));
            sender.sendMessage("§7Telegram: §f" + onOff(getConfig().getBoolean("telegram.enabled", false)));
            sender.sendMessage("§7BanWave: §f" + onOff(getConfig().getBoolean("settings.banwave-enabled", true)));
            sender.sendMessage("§8§m--------------------------");
            return true;
        }

        if (args[0].equalsIgnoreCase("info")) {
            long uptimeMillis = System.currentTimeMillis() - startTime;
            long seconds = uptimeMillis / 1000;
            long minutes = seconds / 60;
            long hours = minutes / 60;

            sender.sendMessage("§8§m--------------------------");
            sender.sendMessage(prefix() + " §fИнформация:");
            sender.sendMessage("§7Название: §fArslanAntiCheat");
            sender.sendMessage("§7Версия: §f2.3");
            sender.sendMessage("§7Автор: §fArslan");
            sender.sendMessage("§7Платформа: §fPaper/Spigot 1.20.4");
            sender.sendMessage("§7Checks: §f11");
            sender.sendMessage("§7Telegram: §f" + onOff(getConfig().getBoolean("telegram.enabled", false)));
            sender.sendMessage("§7BanWave: §f" + onOff(getConfig().getBoolean("settings.banwave-enabled", true)));
            sender.sendMessage("§7Uptime: §f" + hours + "h " + (minutes % 60) + "m " + (seconds % 60) + "s");
            sender.sendMessage("§8§m--------------------------");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage(prefix() + " §aКонфиг перезагружен.");
            return true;
        }

        if (args[0].equalsIgnoreCase("vl")) {
            if (args.length < 2) {
                sender.sendMessage(prefix() + " §cИспользуй: /ac vl <ник>");
                return true;
            }

            Player target = Bukkit.getPlayer(args[1]);

            if (target == null) {
                sender.sendMessage(prefix() + " §cИгрок не найден.");
                return true;
            }

            int vl = violationManager.getViolations(target);
            sender.sendMessage(prefix() + " §fИгрок §e" + target.getName() + " §fVL: §c" + vl);
            return true;
        }

        if (args[0].equalsIgnoreCase("reset")) {
            if (args.length < 2) {
                sender.sendMessage(prefix() + " §cИспользуй: /ac reset <ник>");
                return true;
            }

            Player target = Bukkit.getPlayer(args[1]);

            if (target == null) {
                sender.sendMessage(prefix() + " §cИгрок не найден.");
                return true;
            }

            violationManager.reset(target);
            sender.sendMessage(prefix() + " §aVL игрока " + target.getName() + " сброшен.");
            return true;
        }

        if (args[0].equalsIgnoreCase("banwave")) {
            if (args.length < 2) {
                sender.sendMessage(prefix() + " §cИспользуй: /ac banwave list|execute|clear");
                return true;
            }

            if (args[1].equalsIgnoreCase("list")) {
                sender.sendMessage(prefix() + " §fОчередь BanWave: §c" + banWaveManager.size());

                for (Map.Entry<UUID, String> entry : banWaveManager.getQueue().entrySet()) {
                    OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(entry.getKey());
                    String name = offlinePlayer.getName() != null ? offlinePlayer.getName() : entry.getKey().toString();

                    sender.sendMessage("§7- §e" + name + " §7| §f" + entry.getValue());
                }

                return true;
            }

            if (args[1].equalsIgnoreCase("execute")) {
                int count = banWaveManager.execute();
                sender.sendMessage(prefix() + " §cBanWave выполнен. Забанено: " + count);
                return true;
            }

            if (args[1].equalsIgnoreCase("clear")) {
                banWaveManager.clear();
                sender.sendMessage(prefix() + " §aОчередь BanWave очищена.");
                return true;
            }

            sender.sendMessage(prefix() + " §cНеизвестная banwave-команда.");
            return true;
        }

        sender.sendMessage(prefix() + " §cНеизвестная команда.");
        return true;
    }
}

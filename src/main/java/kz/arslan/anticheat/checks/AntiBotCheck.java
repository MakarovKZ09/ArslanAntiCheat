package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.InetAddress;
import java.util.*;

public class AntiBotCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;

    private final Map<String, List<Long>> joinsByIp = new HashMap<>();
    private final List<Long> globalJoins = new ArrayList<>();

    public AntiBotCheck(JavaPlugin plugin, ViolationManager violationManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!plugin.getConfig().getBoolean("checks.antibot.enabled", true)) return;

        Player player = event.getPlayer();

        if (player.getAddress() == null || player.getAddress().getAddress() == null) return;

        InetAddress address = player.getAddress().getAddress();
        String ip = address.getHostAddress();

        long now = System.currentTimeMillis();

        int ipWindowSeconds = plugin.getConfig().getInt("checks.antibot.ip-window-seconds", 60);
        int maxJoinsPerIp = plugin.getConfig().getInt("checks.antibot.max-joins-per-ip", 3);

        int globalWindowSeconds = plugin.getConfig().getInt("checks.antibot.global-window-seconds", 30);
        int maxGlobalJoins = plugin.getConfig().getInt("checks.antibot.max-global-joins", 10);

        joinsByIp.putIfAbsent(ip, new ArrayList<>());
        List<Long> ipJoins = joinsByIp.get(ip);

        ipJoins.add(now);
        ipJoins.removeIf(time -> now - time > ipWindowSeconds * 1000L);

        globalJoins.add(now);
        globalJoins.removeIf(time -> now - time > globalWindowSeconds * 1000L);

        if (ipJoins.size() > maxJoinsPerIp) {
            violationManager.flag(
                    player,
                    "AntiBot",
                    "too many joins from ip=" + ip + ", count=" + ipJoins.size()
            );

            player.kickPlayer("§cAntiBot protection\n§7Too many joins from your IP.");
            return;
        }

        if (globalJoins.size() > maxGlobalJoins) {
            Bukkit.broadcast(
                    plugin.getConfig().getString("settings.prefix", "§c[ArslanAC]")
                            + " §cВозможная bot-атака: joins=" + globalJoins.size()
                            + " за " + globalWindowSeconds + "s",
                    "arslanac.alerts"
            );

            violationManager.flag(
                    player,
                    "AntiBot",
                    "global join flood=" + globalJoins.size()
            );

            player.kickPlayer("§cAntiBot protection\n§7Server is under join flood protection.");
        }
    }
}

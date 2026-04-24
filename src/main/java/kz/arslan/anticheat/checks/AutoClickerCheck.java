package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AutoClickerCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;
    private final Map<UUID, List<Long>> clicks = new HashMap<>();

    public AutoClickerCheck(JavaPlugin plugin, ViolationManager violationManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
    }

    @EventHandler
    public void onSwing(PlayerAnimationEvent event) {
        if (!plugin.getConfig().getBoolean("checks.autoclicker.enabled", true)) return;

        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        long now = System.currentTimeMillis();

        clicks.putIfAbsent(uuid, new ArrayList<>());
        List<Long> list = clicks.get(uuid);

        list.add(now);
        list.removeIf(time -> now - time > 1000);

        int cps = list.size();
        int maxCps = plugin.getConfig().getInt("checks.autoclicker.max-cps", 16);

        if (cps > maxCps) {
            violationManager.flag(player, "AutoClicker", "CPS=" + cps + ", max=" + maxCps);
        }
    }
}

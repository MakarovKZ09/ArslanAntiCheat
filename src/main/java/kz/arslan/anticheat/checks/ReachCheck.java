package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class ReachCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;

    public ReachCheck(JavaPlugin plugin, ViolationManager violationManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!plugin.getConfig().getBoolean("checks.reach.enabled", true)) return;
        if (!(event.getDamager() instanceof Player player)) return;

        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;

        Entity target = event.getEntity();

        double distance = player.getLocation().distance(target.getLocation());
        double maxReach = plugin.getConfig().getDouble("checks.reach.max-reach", 3.35);

        if (distance > maxReach) {
            violationManager.flag(player, "Reach", "distance=" + round(distance) + ", max=" + maxReach);
            event.setCancelled(true);
        }
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

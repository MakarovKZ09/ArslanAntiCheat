package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.setback.SetbackManager;
import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class SpeedCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;
    private final SetbackManager setbackManager;

    public SpeedCheck(JavaPlugin plugin, ViolationManager violationManager, SetbackManager setbackManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
        this.setbackManager = setbackManager;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("checks.speed.enabled", true)) return;

        Player player = event.getPlayer();

        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;
        if (player.isFlying() || player.isInsideVehicle() || player.isGliding() || player.isSwimming()) return;
        if (event.getTo() == null) return;
        if (event.getFrom().getWorld() == null || event.getTo().getWorld() == null) return;

        Location from = event.getFrom();
        Location to = event.getTo();

        if (!from.getWorld().equals(to.getWorld())) return;

        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double distanceXZ = Math.sqrt(dx * dx + dz * dz);

        double maxWalk = plugin.getConfig().getDouble("checks.speed.max-walk", 0.32);
        double maxSprint = plugin.getConfig().getDouble("checks.speed.max-sprint", 0.42);

        double maxAllowed = player.isSprinting() ? maxSprint : maxWalk;

        if (distanceXZ > maxAllowed) {
            violationManager.flag(player, "Speed", "distance=" + round(distanceXZ) + ", max=" + maxAllowed);
            event.setCancelled(true);
        } else {
            setbackManager.updateSafeLocation(player);
            violationManager.reduce(player);
        }
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.setback.SetbackManager;
import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FlyCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;
    private final SetbackManager setbackManager;
    private final Map<UUID, Integer> airTicks = new HashMap<>();

    public FlyCheck(JavaPlugin plugin, ViolationManager violationManager, SetbackManager setbackManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
        this.setbackManager = setbackManager;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("checks.fly.enabled", true)) return;

        Player player = event.getPlayer();

        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;
        if (player.getAllowFlight() || player.isFlying() || player.isGliding() || player.isInsideVehicle()) return;
        if (event.getTo() == null) return;

        boolean onGround = player.isOnGround();
        boolean blockBelow = player.getLocation().clone().subtract(0, 1, 0).getBlock().getType() != Material.AIR;

        UUID uuid = player.getUniqueId();

        if (onGround || blockBelow || player.isSwimming()) {
            airTicks.put(uuid, 0);
            setbackManager.updateSafeLocation(player);
            violationManager.reduce(player);
            return;
        }

        int ticks = airTicks.getOrDefault(uuid, 0) + 1;
        airTicks.put(uuid, ticks);

        int maxAirTicks = plugin.getConfig().getInt("checks.fly.max-air-ticks", 25);
        double yDiff = event.getTo().getY() - event.getFrom().getY();

        if (ticks > maxAirTicks && yDiff >= -0.05) {
            violationManager.flag(player, "Fly", "airTicks=" + ticks + ", yDiff=" + round(yDiff));
            event.setCancelled(true);
        }
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ScaffoldCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;

    private final Map<UUID, Long> lastPlaceTime = new HashMap<>();
    private final Map<UUID, Integer> suspiciousPlaces = new HashMap<>();

    public ScaffoldCheck(JavaPlugin plugin, ViolationManager violationManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!plugin.getConfig().getBoolean("checks.scaffold.enabled", true)) return;

        Player player = event.getPlayer();

        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;
        if (player.isFlying() || player.isInsideVehicle()) return;

        UUID uuid = player.getUniqueId();

        long now = System.currentTimeMillis();
        long last = lastPlaceTime.getOrDefault(uuid, 0L);
        long diff = now - last;

        lastPlaceTime.put(uuid, now);

        int minPlaceDelayMs = plugin.getConfig().getInt("checks.scaffold.min-place-delay-ms", 90);
        int maxSuspiciousPlaces = plugin.getConfig().getInt("checks.scaffold.max-suspicious-places", 5);
        double maxDownDistance = plugin.getConfig().getDouble("checks.scaffold.max-down-distance", 1.8);

        int suspicious = suspiciousPlaces.getOrDefault(uuid, 0);

        Location playerLoc = player.getLocation();
        Location blockLoc = event.getBlockPlaced().getLocation();

        boolean fastPlace = diff > 0 && diff < minPlaceDelayMs;
        boolean blockUnderPlayer =
                Math.abs(blockLoc.getX() + 0.5 - playerLoc.getX()) < 1.5
                        && Math.abs(blockLoc.getZ() + 0.5 - playerLoc.getZ()) < 1.5
                        && playerLoc.getY() - blockLoc.getY() <= maxDownDistance;

        boolean lookingTooHigh = player.getLocation().getPitch() < 25;

        if (fastPlace) suspicious++;
        if (blockUnderPlayer && lookingTooHigh) suspicious++;

        if (suspicious >= maxSuspiciousPlaces) {
            violationManager.flag(
                    player,
                    "Scaffold",
                    "delay=" + diff + "ms, underPlayer=" + blockUnderPlayer + ", pitch=" + round(player.getLocation().getPitch())
            );

            event.setCancelled(true);
            suspicious = 0;
        }

        suspiciousPlaces.put(uuid, Math.max(0, suspicious - 1));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

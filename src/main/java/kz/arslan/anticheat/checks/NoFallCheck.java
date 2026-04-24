package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NoFallCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;
    private final Map<UUID, Double> maxFallDistance = new HashMap<>();

    public NoFallCheck(JavaPlugin plugin, ViolationManager violationManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("checks.nofall.enabled", true)) return;

        Player player = event.getPlayer();

        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;
        if (player.isFlying() || player.isGliding() || player.isInsideVehicle()) return;

        UUID uuid = player.getUniqueId();

        double fallDistance = player.getFallDistance();

        if (fallDistance > maxFallDistance.getOrDefault(uuid, 0.0)) {
            maxFallDistance.put(uuid, fallDistance);
        }

        if (player.isOnGround()) {
            double maxFall = maxFallDistance.getOrDefault(uuid, 0.0);
            double minFallDistance = plugin.getConfig().getDouble("checks.nofall.min-fall-distance", 5.0);

            if (maxFall > minFallDistance && player.getNoDamageTicks() > 0) {
                violationManager.flag(player, "NoFall", "fallDistance=" + round(maxFall));
            }

            maxFallDistance.put(uuid, 0.0);
        }
    }

    @EventHandler
    public void onFallDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            maxFallDistance.put(player.getUniqueId(), 0.0);
        }
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

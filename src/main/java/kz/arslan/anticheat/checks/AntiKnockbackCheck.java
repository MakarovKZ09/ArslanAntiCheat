package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AntiKnockbackCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;

    private final Map<UUID, Long> lastHitTime = new HashMap<>();
    private final Map<UUID, Vector> lastLocationAfterHit = new HashMap<>();
    private final Map<UUID, Integer> suspiciousNoKb = new HashMap<>();

    public AntiKnockbackCheck(JavaPlugin plugin, ViolationManager violationManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!plugin.getConfig().getBoolean("checks.antiknockback.enabled", true)) return;
        if (!(event.getEntity() instanceof Player player)) return;

        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;
        if (player.isFlying() || player.isInsideVehicle()) return;

        UUID uuid = player.getUniqueId();

        lastHitTime.put(uuid, System.currentTimeMillis());
        lastLocationAfterHit.put(uuid, player.getLocation().toVector());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("checks.antiknockback.enabled", true)) return;

        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        if (!lastHitTime.containsKey(uuid)) return;
        if (event.getTo() == null) return;

        long now = System.currentTimeMillis();
        long hitTime = lastHitTime.get(uuid);

        int checkDelayMs = plugin.getConfig().getInt("checks.antiknockback.check-delay-ms", 450);
        int maxSuspicious = plugin.getConfig().getInt("checks.antiknockback.max-suspicious", 3);
        double minMovement = plugin.getConfig().getDouble("checks.antiknockback.min-movement", 0.15);

        if (now - hitTime < checkDelayMs) {
            return;
        }

        Vector start = lastLocationAfterHit.get(uuid);
        Vector current = player.getLocation().toVector();

        if (start == null) {
            lastHitTime.remove(uuid);
            return;
        }

        double moved = current.distance(start);

        int suspicious = suspiciousNoKb.getOrDefault(uuid, 0);

        if (moved < minMovement && !player.isOnGround()) {
            suspicious++;
        } else {
            suspicious = Math.max(0, suspicious - 1);
        }

        if (suspicious >= maxSuspicious) {
            violationManager.flag(
                    player,
                    "AntiKnockback",
                    "moved=" + round(moved) + ", min=" + minMovement
            );

            suspicious = 0;
        }

        suspiciousNoKb.put(uuid, suspicious);
        lastHitTime.remove(uuid);
        lastLocationAfterHit.remove(uuid);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KillAuraCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;

    private final Map<UUID, Long> lastAttackTime = new HashMap<>();
    private final Map<UUID, UUID> lastTarget = new HashMap<>();
    private final Map<UUID, Integer> suspiciousHits = new HashMap<>();

    public KillAuraCheck(JavaPlugin plugin, ViolationManager violationManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
    }

    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!plugin.getConfig().getBoolean("checks.killaura.enabled", true)) return;
        if (!(event.getDamager() instanceof Player player)) return;

        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;

        Entity target = event.getEntity();

        UUID playerId = player.getUniqueId();
        UUID targetId = target.getUniqueId();

        long now = System.currentTimeMillis();
        long last = lastAttackTime.getOrDefault(playerId, 0L);
        long diff = now - last;

        lastAttackTime.put(playerId, now);

        int suspicious = suspiciousHits.getOrDefault(playerId, 0);

        int minHitDelayMs = plugin.getConfig().getInt("checks.killaura.min-hit-delay-ms", 80);
        int maxSuspiciousHits = plugin.getConfig().getInt("checks.killaura.max-suspicious-hits", 4);
        double maxAngle = plugin.getConfig().getDouble("checks.killaura.max-angle", 75.0);

        if (diff > 0 && diff < minHitDelayMs) {
            suspicious++;
        }

        UUID previousTarget = lastTarget.get(playerId);

        if (previousTarget != null && !previousTarget.equals(targetId) && diff < 250) {
            suspicious++;
        }

        lastTarget.put(playerId, targetId);

        double angle = getAngleToTarget(player, target);

        if (angle > maxAngle) {
            suspicious++;
        }

        if (suspicious >= maxSuspiciousHits) {
            violationManager.flag(
                    player,
                    "KillAura",
                    "angle=" + round(angle) + ", hitDelay=" + diff + "ms, suspiciousHits=" + suspicious
            );

            suspicious = 0;
        }

        suspiciousHits.put(playerId, Math.max(0, suspicious - 1));
    }

    private double getAngleToTarget(Player player, Entity target) {
        Location eye = player.getEyeLocation();
        Location targetLoc = target.getLocation().add(0, target.getHeight() / 2.0, 0);

        double dx = targetLoc.getX() - eye.getX();
        double dy = targetLoc.getY() - eye.getY();
        double dz = targetLoc.getZ() - eye.getZ();

        double yawToTarget = Math.toDegrees(Math.atan2(-dx, dz));
        double pitchToTarget = Math.toDegrees(-Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));

        double yawDiff = Math.abs(normalizeAngle(player.getLocation().getYaw() - yawToTarget));
        double pitchDiff = Math.abs(player.getLocation().getPitch() - pitchToTarget);

        return Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);
    }

    private double normalizeAngle(double angle) {
        angle %= 360.0;

        if (angle >= 180.0) {
            angle -= 360.0;
        }

        if (angle < -180.0) {
            angle += 360.0;
        }

        return angle;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

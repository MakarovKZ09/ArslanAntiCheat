package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TimerCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;

    private final Map<UUID, Long> lastMoveTime = new HashMap<>();
    private final Map<UUID, Integer> fastPackets = new HashMap<>();

    public TimerCheck(JavaPlugin plugin, ViolationManager violationManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("checks.timer.enabled", true)) return;

        Player player = event.getPlayer();

        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;
        if (event.getTo() == null) return;

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        long last = lastMoveTime.getOrDefault(uuid, 0L);

        lastMoveTime.put(uuid, now);

        if (last == 0L) return;

        long diff = now - last;

        int minMoveDelayMs = plugin.getConfig().getInt("checks.timer.min-move-delay-ms", 35);
        int maxFastPackets = plugin.getConfig().getInt("checks.timer.max-fast-packets", 12);

        int current = fastPackets.getOrDefault(uuid, 0);

        if (diff > 0 && diff < minMoveDelayMs) {
            current++;
        } else {
            current = Math.max(0, current - 1);
        }

        if (current >= maxFastPackets) {
            violationManager.flag(
                    player,
                    "Timer",
                    "moveDelay=" + diff + "ms, fastPackets=" + current
            );

            current = 0;
        }

        fastPackets.put(uuid, current);
    }
}

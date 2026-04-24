package kz.arslan.anticheat.setback;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SetbackManager {

    private final Map<UUID, Location> lastSafeLocations = new HashMap<>();

    public void updateSafeLocation(Player player) {
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;
        if (player.isFlying() || player.isInsideVehicle() || player.isGliding()) return;
        if (!player.isOnGround()) return;

        lastSafeLocations.put(player.getUniqueId(), player.getLocation().clone());
    }

    public void setback(Player player) {
        Location safe = lastSafeLocations.get(player.getUniqueId());

        if (safe != null && safe.getWorld() != null) {
            player.teleport(safe);
        }
    }

    public void clear(Player player) {
        lastSafeLocations.remove(player.getUniqueId());
    }
}

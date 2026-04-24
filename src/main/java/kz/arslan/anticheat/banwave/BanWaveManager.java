package kz.arslan.anticheat.banwave;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BanWaveManager {

    private final JavaPlugin plugin;
    private final Map<UUID, String> queue = new HashMap<>();

    public BanWaveManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void add(Player player, String reason) {
        queue.put(player.getUniqueId(), reason);
    }

    public boolean isQueued(Player player) {
        return queue.containsKey(player.getUniqueId());
    }

    public int size() {
        return queue.size();
    }

    public Map<UUID, String> getQueue() {
        return queue;
    }

    public void clear() {
        queue.clear();
    }

    public int execute() {
        int banned = 0;

        for (Map.Entry<UUID, String> entry : queue.entrySet()) {
            UUID uuid = entry.getKey();
            String reason = entry.getValue();

            OfflinePlayer target = Bukkit.getOfflinePlayer(uuid);

            if (target.getName() != null) {
                Bukkit.getBanList(BanList.Type.NAME).addBan(
                        target.getName(),
                        "ArslanAC BanWave: " + reason,
                        null,
                        "ArslanAntiCheat"
                );

                Player online = Bukkit.getPlayer(uuid);

                if (online != null) {
                    online.kickPlayer(
                            "§cВы были забанены античитом\n" +
                            "§7Причина: " + reason
                    );
                }

                banned++;
            }
        }

        queue.clear();

        plugin.getLogger().info("BanWave executed. Banned: " + banned);

        return banned;
    }
}

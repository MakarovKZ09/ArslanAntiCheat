package kz.arslan.anticheat.checks;

import kz.arslan.anticheat.violations.ViolationManager;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class XRayCheck implements Listener {

    private final JavaPlugin plugin;
    private final ViolationManager violationManager;

    private final Map<UUID, List<Long>> oreBreaks = new HashMap<>();

    private final Set<Material> valuableOres = EnumSet.of(
            Material.DIAMOND_ORE,
            Material.DEEPSLATE_DIAMOND_ORE,
            Material.EMERALD_ORE,
            Material.DEEPSLATE_EMERALD_ORE,
            Material.ANCIENT_DEBRIS,
            Material.GOLD_ORE,
            Material.DEEPSLATE_GOLD_ORE
    );

    public XRayCheck(JavaPlugin plugin, ViolationManager violationManager) {
        this.plugin = plugin;
        this.violationManager = violationManager;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.getConfig().getBoolean("checks.xray.enabled", true)) return;

        Player player = event.getPlayer();

        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;

        Material blockType = event.getBlock().getType();

        if (!valuableOres.contains(blockType)) return;

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        oreBreaks.putIfAbsent(uuid, new ArrayList<>());
        List<Long> breaks = oreBreaks.get(uuid);

        int windowSeconds = plugin.getConfig().getInt("checks.xray.window-seconds", 300);
        int maxOres = plugin.getConfig().getInt("checks.xray.max-valuable-ores", 12);

        breaks.add(now);
        breaks.removeIf(time -> now - time > windowSeconds * 1000L);

        int count = breaks.size();

        if (count >= maxOres) {
            violationManager.flag(
                    player,
                    "XRay",
                    "valuableOres=" + count + ", window=" + windowSeconds + "s, lastOre=" + blockType.name()
            );

            breaks.clear();
        }
    }
}

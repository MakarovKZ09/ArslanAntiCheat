package kz.arslan.anticheat.gui;

import kz.arslan.anticheat.alerts.TelegramAlertManager;
import kz.arslan.anticheat.banwave.BanWaveManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public class ACGuiListener implements Listener {

    private final JavaPlugin plugin;
    private final BanWaveManager banWaveManager;
    private final TelegramAlertManager telegramAlertManager;

    public ACGuiListener(JavaPlugin plugin, BanWaveManager banWaveManager, TelegramAlertManager telegramAlertManager) {
        this.plugin = plugin;
        this.banWaveManager = banWaveManager;
        this.telegramAlertManager = telegramAlertManager;
    }

    public void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_RED + "ArslanAntiCheat");

        inv.setItem(10, item(Material.COMPASS, "§aStatus", "§7Показать статус античита"));
        inv.setItem(11, item(Material.REDSTONE_TORCH, "§eChecks", "§7Показать включённые проверки"));
        inv.setItem(12, item(Material.BOOK, "§bInfo", "§7Информация о плагине"));
        inv.setItem(13, item(Material.PAPER, "§dTest Alert", "§7Отправить тест в Telegram"));
        inv.setItem(14, item(Material.ANVIL, "§cBanWave", "§7Показать очередь BanWave"));
        inv.setItem(16, item(Material.BARRIER, "§4Close", "§7Закрыть меню"));

        player.openInventory(inv);
    }

    private ItemStack item(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(Arrays.asList(lore));
            item.setItemMeta(meta);
        }

        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(ChatColor.DARK_RED + "ArslanAntiCheat")) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        ItemStack clicked = event.getCurrentItem();

        if (clicked == null || clicked.getType() == Material.AIR || clicked.getItemMeta() == null) {
            return;
        }

        String name = clicked.getItemMeta().getDisplayName();

        if (name.contains("Status")) {
            player.closeInventory();
            player.performCommand("ac status");
            return;
        }

        if (name.contains("Checks")) {
            player.closeInventory();
            player.performCommand("ac checks");
            return;
        }

        if (name.contains("Info")) {
            player.closeInventory();
            player.performCommand("ac info");
            return;
        }

        if (name.contains("Test Alert")) {
            telegramAlertManager.sendRawAlert(
                    player.getName(),
                    "GuiTestAlert",
                    "Проверка Telegram из GUI меню",
                    0
            );
            player.sendMessage("§c[ArslanAC] §aТестовый alert отправлен.");
            return;
        }

        if (name.contains("BanWave")) {
            player.closeInventory();
            player.sendMessage("§c[ArslanAC] §fBanWave queue: §c" + banWaveManager.size());
            player.performCommand("ac banwave list");
            return;
        }

        if (name.contains("Close")) {
            player.closeInventory();
        }
    }
}

package io.github.skywat3r.voiceTP;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;

public class HitListener implements Listener {

    private final VoiceTP plugin;
    private String prefix = "";

    public HitListener(VoiceTP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerHit(EntityDamageByEntityEvent event) {

        if (!(event.getDamager() instanceof Player damager)) return;
        if (!(event.getEntity() instanceof Player victim)) return;

        if (!damager.hasPermission("voicetp.use")) {
            damager.sendMessage("§7[§6VoiceTP§7] §cTu n'as pas la permission.");
            return;
        }

        ItemStack item = damager.getInventory().getItemInMainHand();

        if (item.getType() != Material.PRISMARINE_SHARD) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        String microName = "§6§lMicro §7(Modo)";

        if (!meta.hasDisplayName() && !meta.getDisplayName().equals(microName)) return;

        event.setCancelled(true);

        String mcName = victim.getName();

        if (!plugin.getConfig().contains("players." + mcName)) {
            damager.sendMessage("§7[§6VoiceTP§7] §cCompte Discord non configuré.");
        }

        VoiceTP.getInstance().handleVoiceLogic(plugin, victim, damager);
    }
}

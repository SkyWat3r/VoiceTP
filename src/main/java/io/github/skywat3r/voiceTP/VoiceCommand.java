package io.github.skywat3r.voiceTP;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class VoiceCommand implements CommandExecutor {

    private final VoiceTP plugin;
    private final String prefix = "§7[§6VoiceTP§7] ";

    public VoiceCommand(VoiceTP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player damager)) {
            sender.sendMessage("Commande uniquement en jeu.");
            return true;
        }

        if (!damager.hasPermission("voicetp.use")) {
            damager.sendMessage(prefix + "§cTu n'as pas la permission.");
            return true;
        }

        // ✅ /voice micro
        if (args.length == 1 && args[0].equalsIgnoreCase("micro")) {
            giveMicro(damager);
            return true;
        }

        // ✅ /voice vocal <player>
        if (args.length == 2 && args[0].equalsIgnoreCase("vocal")) {

            Player victim = Bukkit.getPlayer(args[1]);

            if (victim == null) {
                damager.sendMessage(prefix + "§cJoueur introuvable.");
                return true;
            }

            VoiceTP.getInstance().handleVoiceLogic(plugin, victim, damager);
            return true;
        }

        // ❌ Mauvaise utilisation
        damager.sendMessage(prefix + "§cUsage: /voice micro | /voice vocal <player>");
        return true;
    }

    private void giveMicro(Player player) {

        String microName = "§6§lMicro §7(Modo)";

        ItemStack item = new ItemStack(Material.PRISMARINE_SHARD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(microName);
        meta.setLore(java.util.Arrays.asList(
                "§7Permet de déplacer un joueur",
                "§7dans le vocal §bStaff"
        ));

        item.setItemMeta(meta);

        player.getInventory().addItem(item);

        player.sendMessage(prefix + "§aTu as reçu le Micro de modération.");
    }}

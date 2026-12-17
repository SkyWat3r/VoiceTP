package io.github.skywat3r.voiceTP;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class VoiceTP extends JavaPlugin {

    private static JDA jda;
    final String prefix = "§7[§6VoiceTP§7] ";
    private final Map<Long, Long> previousChannels = new HashMap<>();
    private static VoiceTP instance;

    @Override
    public void onEnable() {

        saveDefaultConfig();
        String token = System.getenv("VOICETP_DISCORD_TOKEN");
        if (token == null || token.isBlank() || getConfig().getLong("guild-id") <= 0
                || getConfig().getLong("salon-modo-id") <= 0) {
            getLogger().warning("Configurer VOICETP_DISCORD_TOKEN et plugins/VoiceTP/config.yml avant activation.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        instance = this;
        try {
            jda = JDABuilder.createDefault(token).build();
            jda.awaitReady();
        } catch (Exception e) {
            getLogger().severe("Connexion Discord impossible. Vérifier la configuration.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getServer().getPluginManager().registerEvents(new HitListener(this), this);
        getCommand("voice").setExecutor(new VoiceCommand(this));
    }

    @Override
    public void onDisable() {
        if (jda != null) {
            jda.shutdown();
        }
    }

    public static VoiceTP getInstance() {
        return instance;
    }

    public static JDA getJDA() {
        return jda;
    }

    public void handleVoiceLogic(VoiceTP plugin, Player victim, Player damager) {

        long guildId = plugin.getConfig().getLong("guild-id");
        long salonModoId = plugin.getConfig().getLong("salon-modo-id");

        String mcName = victim.getName();

        if (!plugin.getConfig().contains("players." + mcName)) {
            damager.sendMessage(prefix + "§cCompte Discord non configuré.");
            return;
        }

        long userId = plugin.getConfig().getLong("players." + mcName + ".discord-id");
        long salonPersoId = plugin.getConfig().getLong("players." + mcName + ".salon-id");

        List<Long> generalChannels = plugin.getConfig().getLongList("general-channels");

        var guild = VoiceTP.getJDA().getGuildById(guildId);
        if (guild == null) return;

        var member = guild.retrieveMemberById(userId).complete();
        if (member == null) return;

        var voiceState = member.getVoiceState();

        if (voiceState == null || !voiceState.inAudioChannel()) {
            damager.sendMessage(prefix + "§cPas connecté en vocal.");
            victim.sendTitle(
                    ChatColor.DARK_RED + "REJOINS LE VOCAL",
                    ChatColor.GRAY + "Connecte toi sur le Discord",
                    10,
                    60,
                    10
            );
            return;
        }

        long currentChannelId = voiceState.getChannel().getIdLong();

        // 🔄 SI EN STAFF → RETOUR AU SALON PRECEDENT
        if (currentChannelId == salonModoId) {

            if (!previousChannels.containsKey(userId)) {
                damager.sendMessage(prefix + "§cAucun salon précédent enregistré.");
                return;
            }

            long previousChannelId = previousChannels.get(userId);

            guild.moveVoiceMember(
                    member,
                    guild.getVoiceChannelById(previousChannelId)
            ).queue();

            previousChannels.remove(userId);

            damager.sendMessage(prefix + "§a" + victim.getName() + " est retourné dans son salon précédent.");
            victim.sendMessage(prefix + "§aDiscussion terminée.");
            return;
        }

        // 🔄 SI EN SALON PERSO OU GENERAL → MOVE STAFF
        if (currentChannelId == salonPersoId || generalChannels.contains(currentChannelId)) {

            // Sauvegarde du channel actuel
            previousChannels.put(userId, currentChannelId);

            guild.moveVoiceMember(
                    member,
                    guild.getVoiceChannelById(salonModoId)
            ).queue();

            damager.sendMessage(prefix + "§eTu viens de déplacer §a" + victim.getName() + " §edans le vocal §bStaff§7.");
            victim.sendMessage(prefix + "§b" + damager.getName() + " §7t'a déplacé en salon §bStaff§7.");
            return;
        }

        damager.sendMessage(prefix + "§cCe salon n'est pas autorisé.");
    }

}

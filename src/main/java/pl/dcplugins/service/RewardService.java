package pl.dcplugins.service;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import pl.dcplugins.hook.VaultHook;
import pl.dcplugins.model.Reward;
import pl.dcplugins.util.PluginLogger;

/** Wydawanie nagród: pieniądze przez Vault i komendy z konsoli. */
public final class RewardService {

    private final VaultHook economy;
    private final PluginLogger logger;
    private boolean warnedNoEconomy;

    public RewardService(VaultHook economy, PluginLogger logger) {
        this.economy = economy;
        this.logger = logger;
    }

    public void give(Player player, Reward reward, String questId) {
        if (reward.money() > 0) {
            if (!economy.available()) {
                if (!warnedNoEconomy) {
                    logger.warn("Zadanie " + questId + " ma nagrodę money, ale brak Vault z pluginem ekonomii — "
                            + "pieniądze nie zostały wypłacone.");
                    warnedNoEconomy = true;
                }
            } else if (!economy.deposit(player, reward.money())) {
                logger.warn("Nie udało się wypłacić " + reward.money() + " graczowi " + player.getName()
                        + " za zadanie " + questId + ".");
            }
        }
        for (String command : reward.commands()) {
            String line = command.replace("<player>", player.getName())
                    .replace("<uuid>", player.getUniqueId().toString());
            if (line.startsWith("/")) line = line.substring(1);
            if (line.isBlank()) continue;
            try {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), line);
            } catch (RuntimeException e) {
                logger.warn("Błąd komendy nagrody zadania " + questId + " (" + line + "): " + e.getMessage());
            }
        }
    }
}

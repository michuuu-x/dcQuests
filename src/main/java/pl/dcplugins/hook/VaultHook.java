package pl.dcplugins.hook;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

/** Jedyne miejsce w pluginie, które rozmawia z Vault Economy (zależność opcjonalna — nagrody {@code money}). */
public final class VaultHook {

    public static final String PLUGIN_NAME = "Vault";

    private Economy economy;

    public VaultHook(JavaPlugin plugin) {
        if (!plugin.getServer().getPluginManager().isPluginEnabled(PLUGIN_NAME)) return;
        try {
            RegisteredServiceProvider<Economy> rsp =
                    plugin.getServer().getServicesManager().getRegistration(Economy.class);
            if (rsp != null) economy = rsp.getProvider();
        } catch (NoClassDefFoundError e) {
            economy = null;
        }
    }

    public boolean available() {
        return economy != null;
    }

    /** Wypłata; {@code false}, gdy brak ekonomii albo transakcja się nie udała. */
    public boolean deposit(Player player, double amount) {
        if (economy == null || amount <= 0) return false;
        return economy.depositPlayer(player, amount).transactionSuccess();
    }
}

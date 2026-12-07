package pl.dcplugins.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import pl.dcplugins.service.PlayerDataService;

/** Wczytanie danych zadań przy wejściu i zapis przy wyjściu. */
public final class PlayerListener implements Listener {

    private final PlayerDataService players;

    public PlayerListener(PlayerDataService players) {
        this.players = players;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        players.load(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        players.unload(event.getPlayer());
    }
}

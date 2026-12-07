package pl.dcplugins.listener;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import pl.dcplugins.model.ObjectiveType;
import pl.dcplugins.service.QuestService;

import java.util.Locale;

/** Cele związane z graczem: ADVANCEMENT_COMPLETED, LEVEL_CHANGE, JUMP, DEATH. */
public final class PlayerObjectiveListener implements Listener {

    private final QuestService quests;

    public PlayerObjectiveListener(QuestService quests) {
        this.quests = quests;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        if (event.getAdvancement().getDisplay() == null) return; // receptury i ukryte osiągnięcia techniczne
        quests.progress(event.getPlayer(), ObjectiveType.ADVANCEMENT_COMPLETED,
                event.getAdvancement().getKey().toString().toLowerCase(Locale.ROOT), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLevel(PlayerLevelChangeEvent event) {
        int gained = event.getNewLevel() - event.getOldLevel();
        if (gained > 0) quests.progress(event.getPlayer(), ObjectiveType.LEVEL_CHANGE, null, gained);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJump(PlayerJumpEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.JUMP, null, 1);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.DEATH, null, 1);
    }
}

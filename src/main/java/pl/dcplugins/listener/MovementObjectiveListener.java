package pl.dcplugins.listener;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.model.ObjectiveType;
import pl.dcplugins.service.QuestService;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Cele związane z ruchem (postęp = przebyte bloki): WALK, SPRINT, SNEAK, SWIM, AVIATE, RIDE_MOB, RIDE_VEHICLE.
 * Ułamki bloków są sumowane w pamięci, a do zadań trafiają dopiero pełne bloki.
 */
public final class MovementObjectiveListener implements Listener {

    /** Dłuższy skok między dwoma pakietami ruchu to teleport, nie przebyta droga. */
    private static final double MAX_STEP = 10.0;

    private final QuestService quests;
    private final Map<UUID, EnumMap<ObjectiveType, Double>> distances = new HashMap<>();

    public MovementObjectiveListener(QuestService quests) {
        this.quests = quests;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!event.hasChangedPosition()) return;
        Player player = event.getPlayer();
        if (player.isInsideVehicle() || player.isFlying()) return;

        ObjectiveType type;
        if (player.isGliding()) type = ObjectiveType.AVIATE;
        else if (player.isSwimming() || player.isInWater()) type = ObjectiveType.SWIM;
        else if (player.isSneaking()) type = ObjectiveType.SNEAK;
        else if (player.isSprinting()) type = ObjectiveType.SPRINT;
        else type = ObjectiveType.WALK;

        boolean threeD = type == ObjectiveType.AVIATE || type == ObjectiveType.SWIM;
        add(player, type, null, distance(event.getFrom(), event.getTo(), threeD));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onVehicleMove(VehicleMoveEvent event) {
        Entity vehicle = event.getVehicle();
        ObjectiveType type = vehicle instanceof LivingEntity ? ObjectiveType.RIDE_MOB : ObjectiveType.RIDE_VEHICLE;
        double distance = distance(event.getFrom(), event.getTo(), false);
        for (Entity passenger : vehicle.getPassengers()) {
            if (passenger instanceof Player player) add(player, type, vehicle.getType().name(), distance);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        distances.remove(event.getPlayer().getUniqueId());
    }

    private void add(Player player, ObjectiveType type, @Nullable String key, double distance) {
        if (distance <= 0 || distance > MAX_STEP) return;
        EnumMap<ObjectiveType, Double> sums = distances.computeIfAbsent(player.getUniqueId(),
                id -> new EnumMap<>(ObjectiveType.class));
        double sum = sums.getOrDefault(type, 0.0) + distance;
        long blocks = (long) sum;
        sums.put(type, sum - blocks);
        if (blocks > 0) quests.progress(player, type, key, blocks);
    }

    private static double distance(Location from, Location to, boolean threeD) {
        if (from.getWorld() != to.getWorld()) return 0;
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double dy = threeD ? to.getY() - from.getY() : 0;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}

package pl.dcplugins.listener;

import org.bukkit.Material;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityMountEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import pl.dcplugins.model.ObjectiveType;
import pl.dcplugins.service.ObjectKeys;
import pl.dcplugins.service.QuestService;

/**
 * Cele związane z mobami: KILL, BREED_ENTITY, TAME_ENTITY, SHEAR, MILK, INTERACT_ENTITY, DEAL_DAMAGE, TAKE_DAMAGE,
 * RESURRECT_PLAYER, MOUNT_ENTITY, FISH_CAUGHT, SHOOT_BOW.
 */
public final class EntityObjectiveListener implements Listener {

    private final QuestService quests;
    private final ObjectKeys keys;

    public EntityObjectiveListener(QuestService quests, ObjectKeys keys) {
        this.quests = quests;
        this.keys = keys;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null) quests.progress(killer, ObjectiveType.KILL, event.getEntityType().name(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreed(EntityBreedEvent event) {
        if (event.getBreeder() instanceof Player player) {
            quests.progress(player, ObjectiveType.BREED_ENTITY, event.getEntity().getType().name(), 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTame(EntityTameEvent event) {
        if (event.getOwner() instanceof Player player) {
            quests.progress(player, ObjectiveType.TAME_ENTITY, event.getEntityType().name(), 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShear(PlayerShearEntityEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.SHEAR, event.getEntity().getType().name(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Entity entity = event.getRightClicked();
        String key = entity.getType().name();
        quests.progress(player, ObjectiveType.INTERACT_ENTITY, key, 1);

        ItemStack hand = player.getInventory().getItem(event.getHand() == EquipmentSlot.OFF_HAND
                ? EquipmentSlot.OFF_HAND : EquipmentSlot.HAND);
        if (hand.getType() == Material.BUCKET && isMilkable(entity)) {
            quests.progress(player, ObjectiveType.MILK, key, 1);
        }
    }

    private static boolean isMilkable(Entity entity) {
        boolean type = switch (entity.getType()) {
            case COW, MOOSHROOM, GOAT -> true;
            default -> false;
        };
        return type && (!(entity instanceof Ageable ageable) || ageable.isAdult());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        Player player = null;
        if (event.getDamager() instanceof Player p) player = p;
        else if (event.getDamager() instanceof Projectile projectile && projectile.getShooter() instanceof Player p) player = p;
        if (player == null || player.equals(event.getEntity())) return;
        long damage = (long) Math.ceil(event.getFinalDamage());
        quests.progress(player, ObjectiveType.DEAL_DAMAGE, event.getEntityType().name(), damage);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTakeDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        Entity attacker = event.getDamager();
        if (attacker instanceof Projectile projectile && projectile.getShooter() instanceof Entity shooter) attacker = shooter;
        if (attacker.equals(player)) return;
        long damage = (long) Math.ceil(event.getFinalDamage());
        quests.progress(player, ObjectiveType.TAKE_DAMAGE, attacker.getType().name(), damage);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onResurrect(EntityResurrectEvent event) {
        if (event.getEntity() instanceof Player player) {
            quests.progress(player, ObjectiveType.RESURRECT_PLAYER, null, 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMount(EntityMountEvent event) {
        if (event.getEntity() instanceof Player player) {
            quests.progress(player, ObjectiveType.MOUNT_ENTITY, event.getMount().getType().name(), 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH || !(event.getCaught() instanceof Item item)) return;
        ItemStack stack = item.getItemStack();
        quests.progress(event.getPlayer(), ObjectiveType.FISH_CAUGHT, keys.item(stack), stack.getAmount());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack bow = event.getBow();
        quests.progress(player, ObjectiveType.SHOOT_BOW, keys.item(bow), 1);
    }
}

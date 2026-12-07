package pl.dcplugins.listener;

import io.papermc.paper.entity.Bucketable;
import io.papermc.paper.event.player.PlayerTradeEvent;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketEntityEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerItemMendEvent;
import org.bukkit.event.player.PlayerRiptideEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import java.util.Collection;
import java.util.List;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.model.ObjectiveType;
import pl.dcplugins.service.ObjectKeys;
import pl.dcplugins.service.PlacedBlockTracker;
import pl.dcplugins.service.QuestService;

/**
 * Cele związane z przedmiotami: CRAFT, SMELT, ENCHANT_ITEM, CONSUME, PICKUP_ITEM, BUCKET_USE, BREAK_ITEM,
 * DAMAGE_ITEM, EGG_THROW, RIPTIDE_USE, ITEM_MEND, TRADE.
 */
public final class ItemObjectiveListener implements Listener {

    private final QuestService quests;
    private final PlacedBlockTracker placed;
    private final ConfigManager config;
    private final ObjectKeys keys;

    public ItemObjectiveListener(QuestService quests, PlacedBlockTracker placed, ConfigManager config, ObjectKeys keys) {
        this.quests = quests;
        this.placed = placed;
        this.config = config;
        this.keys = keys;
    }

    /** Ochrona przed farmieniem — ten sam przełącznik co dla bloków (progress.count-placed-blocks: false). */
    private boolean antiFarm() {
        return !config.countPlacedBlocks();
    }

    /**
     * Receptura odwracalna: wynik da się z powrotem przerobić na składnik (pszenica ↔ siano, sztabki ↔ blok).
     * Wytwarzanie w kółko w obie strony nie może nabijać postępu, więc taka receptura się nie liczy.
     */
    private static boolean isReversible(Server server, ItemStack[] matrix, Material result) {
        Material ingredient = null;
        for (ItemStack item : matrix) {
            if (item == null || item.isEmpty()) continue;
            if (ingredient != null && ingredient != item.getType()) return false; // kilka różnych składników
            ingredient = item.getType();
        }
        if (ingredient == null) return false;
        ItemStack resultStack = ItemStack.of(result);
        for (Recipe recipe : server.getRecipesFor(ItemStack.of(ingredient))) {
            Collection<RecipeChoice> choices = switch (recipe) {
                case ShapedRecipe shaped -> shaped.getChoiceMap().values();
                case ShapelessRecipe shapeless -> shapeless.getChoiceList();
                default -> List.of();
            };
            if (onlyUses(choices, resultStack)) return true;
        }
        return false;
    }

    private static boolean onlyUses(Collection<RecipeChoice> choices, ItemStack item) {
        boolean any = false;
        for (RecipeChoice choice : choices) {
            if (choice == null) continue;
            if (!choice.test(item)) return false;
            any = true;
        }
        return any;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        ItemStack result = event.getRecipe().getResult();
        if (antiFarm() && isReversible(player.getServer(), event.getInventory().getMatrix(), result.getType())) return;
        long amount = result.getAmount();
        if (event.isShiftClick()) {
            // Shift-klik wytwarza tyle razy, ile pozwala najmniejszy stos składników
            int crafts = Integer.MAX_VALUE;
            for (ItemStack ingredient : event.getInventory().getMatrix()) {
                if (ingredient != null && !ingredient.isEmpty()) crafts = Math.min(crafts, ingredient.getAmount());
            }
            if (crafts != Integer.MAX_VALUE) amount *= crafts;
        }
        quests.progress(player, ObjectiveType.CRAFT, keys.item(result), amount);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onSmelt(FurnaceExtractEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.SMELT, event.getItemType().name(), event.getItemAmount());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent event) {
        quests.progress(event.getEnchanter(), ObjectiveType.ENCHANT_ITEM, keys.item(event.getItem()), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.CONSUME, keys.item(event.getItem()), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        // Przedmiot wyrzucony przez gracza — inaczej wystarczyłoby wyrzucać i podnosić go w kółko
        if (antiFarm() && event.getItem().getThrower() != null) return;
        ItemStack stack = event.getItem().getItemStack();
        quests.progress(player, ObjectiveType.PICKUP_ITEM, keys.item(stack), stack.getAmount());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent event) {
        // Płyn wylany wcześniej przez gracza — zaczerpnięcie go z powrotem się nie liczy
        if (antiFarm() && placed.consumePlaced(event.getBlockClicked())) return;
        ItemStack filled = event.getItemStack();
        quests.progress(event.getPlayer(), ObjectiveType.BUCKET_USE, filled == null ? null : filled.getType().name(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        if (antiFarm()) {
            // Przy ochronie wylanie się nie liczy (wylej + zaczerpnij = postęp w kółko), a płyn jest oznaczany
            placed.markPlaced(event.getBlock());
            return;
        }
        quests.progress(event.getPlayer(), ObjectiveType.BUCKET_USE, event.getBucket().name(), 1);
    }

    /** Złapanie moba do wiadra (ryba, aksolotl, kijanka) — filtr = wiadro z mobem, np. COD_BUCKET. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBucketEntity(PlayerBucketEntityEvent event) {
        // Mob wypuszczony wcześniej z wiadra — ponowne złapanie się nie liczy
        if (antiFarm() && event.getEntity() instanceof Bucketable mob && mob.isFromBucket()) return;
        quests.progress(event.getPlayer(), ObjectiveType.BUCKET_USE, event.getEntityBucket().getType().name(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onItemBreak(PlayerItemBreakEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.BREAK_ITEM, keys.item(event.getBrokenItem()), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemDamage(PlayerItemDamageEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.DAMAGE_ITEM, keys.item(event.getItem()),
                event.getDamage());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEggThrow(PlayerEggThrowEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.EGG_THROW, keys.item(event.getEgg().getItem()), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRiptide(PlayerRiptideEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.RIPTIDE_USE, keys.item(event.getItem()), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMend(PlayerItemMendEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.ITEM_MEND, keys.item(event.getItem()),
                event.getRepairAmount());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTrade(PlayerTradeEvent event) {
        quests.progress(event.getPlayer(), ObjectiveType.TRADE, keys.item(event.getTrade().getResult()), 1);
    }
}

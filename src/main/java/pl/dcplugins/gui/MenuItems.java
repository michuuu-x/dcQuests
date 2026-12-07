package pl.dcplugins.gui;

import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import pl.dcplugins.config.GuiConfig;
import pl.dcplugins.hook.NexoHook;
import pl.dcplugins.hook.PlaceholderApiHook;
import pl.dcplugins.model.Icon;
import pl.dcplugins.util.Placeholders;
import pl.dcplugins.util.Text;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Tworzenie przedmiotów menu z plików .yml: materiał, główki z własną teksturą, custom-model-data,
 * flagi ItemFlag, nazwa i lore bez kursywy z placeholderami wewnętrznymi i PAPI.
 */
public final class MenuItems {

    private static final String VIEWER_HEAD = "<player>";
    private static final String TEXTURE_URL = "https://textures.minecraft.net/texture/";
    private static final Pattern TEXTURE_HASH = Pattern.compile("[0-9a-fA-F]{40,}");
    private static final int MIN_BASE64_LENGTH = 40;

    private final GuiConfig gui;
    private final PlaceholderApiHook papi;
    private final NexoHook nexo;

    public MenuItems(GuiConfig gui, PlaceholderApiHook papi, NexoHook nexo) {
        this.gui = gui;
        this.papi = papi;
        this.nexo = nexo;
    }

    /**
     * Przedmiot z wyglądu przycisku.
     *
     * @param material materiał ({@code DIAMOND} albo {@code nexo:<id>}), gdy przycisk nie ma własnego, np. ikona
     *                 zadania w stanie zablokowanym; {@code null} = BARRIER
     */
    public ItemStack build(Player viewer, Icon icon, @Nullable String material, String name, List<String> lore,
                           Placeholders values) {
        ItemStack item = base(viewer, icon, material);
        item.setData(DataComponentTypes.CUSTOM_NAME, line(viewer, name, values));
        item.setData(DataComponentTypes.LORE, ItemLore.lore(lines(viewer, lore, values)));
        List<ItemFlag> flags = icon.flags() != null ? icon.flags() : gui.defaultFlags();
        if (!flags.isEmpty()) item.addItemFlags(flags.toArray(ItemFlag[]::new));
        return item;
    }

    public ItemStack button(Player viewer, GuiConfig.Button button, @Nullable String material, Placeholders values) {
        return build(viewer, button.icon(), material, button.name(), button.lore(), values);
    }

    private ItemStack base(@Nullable Player viewer, Icon icon, @Nullable String fallback) {
        ItemStack item = stack(icon.material() != null ? icon.material() : fallback);
        if (icon.head() != null && item.getType() == Material.PLAYER_HEAD) {
            ResolvableProfile profile = headProfile(viewer, icon.head());
            if (profile != null) item.setData(DataComponentTypes.PROFILE, profile);
        }
        if (icon.customModelData() >= 0) {
            item.setData(DataComponentTypes.CUSTOM_MODEL_DATA,
                    CustomModelData.customModelData().addFloat(icon.customModelData()).build());
        }
        return item;
    }

    /**
     * Przedmiot dla nazwy materiału albo {@code nexo:<id>}. Nieznany materiał i niedostępny przedmiot Nexo
     * (brak Nexo, przedmioty jeszcze niewczytane, błędne id) dają BARRIER. Przedmiot Nexo zachowuje swój model,
     * nazwę i lore menu nadpisuje {@link #build}.
     */
    private ItemStack stack(@Nullable String material) {
        if (material == null) return ItemStack.of(Material.BARRIER);
        if (NexoHook.isNexoId(material)) {
            ItemStack item = nexo.item(material);
            return item != null ? item : ItemStack.of(Material.BARRIER);
        }
        Material type = Material.matchMaterial(material);
        return ItemStack.of(type == null || !type.isItem() ? Material.BARRIER : type);
    }

    /** Tekstura główki: {@code <player>}, link lub hash z textures.minecraft.net, base64 albo nick gracza. */
    private @Nullable ResolvableProfile headProfile(@Nullable Player viewer, String head) {
        if (head.equalsIgnoreCase(VIEWER_HEAD)) {
            if (viewer == null) return null;
            return ResolvableProfile.resolvableProfile().name(viewer.getName()).uuid(viewer.getUniqueId()).build();
        }
        String url = null;
        if (head.startsWith("http://") || head.startsWith("https://")) url = head;
        else if (TEXTURE_HASH.matcher(head).matches()) url = TEXTURE_URL + head;
        if (url != null) {
            String json = "{\"textures\":{\"SKIN\":{\"url\":\"" + url + "\"}}}";
            return texture(Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8)));
        }
        if (head.length() >= MIN_BASE64_LENGTH) return texture(head);
        return ResolvableProfile.resolvableProfile().name(head).build();
    }

    private static ResolvableProfile texture(String base64) {
        return ResolvableProfile.resolvableProfile().addProperty(new ProfileProperty("textures", base64)).build();
    }

    /** Przedmiot gracza z dopisanymi liniami lore (oryginalny opis przedmiotu zostaje). */
    public ItemStack withLore(Player viewer, ItemStack original, List<String> extraLore, Placeholders values) {
        ItemStack item = original.clone();
        if (extraLore.isEmpty()) return item;
        ItemLore current = item.getData(DataComponentTypes.LORE);
        List<Component> lore = new ArrayList<>(current == null ? List.of() : current.lines());
        lore.addAll(lines(viewer, extraLore, values));
        item.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
        return item;
    }

    /** Wypełnia puste sloty materiałem z {@code filler} (bez opisu). */
    public void fill(Inventory inventory) {
        if (!gui.fillerEnabled()) return;
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack current = inventory.getItem(slot);
            if (current != null && !current.isEmpty()) continue;
            ItemStack filler = base(null, gui.filler(), Material.BLACK_STAINED_GLASS_PANE.name());
            filler.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay().hideTooltip(true).build());
            inventory.setItem(slot, filler);
        }
    }

    /** Stawia dekoracje menu w wolnych slotach. */
    public void decorate(Inventory inventory, Player viewer, String menu) {
        for (GuiConfig.Decoration decoration : gui.decorations(menu)) {
            ItemStack item = build(viewer, decoration.icon(), null, decoration.name(), decoration.lore(),
                    Placeholders.create());
            for (int slot : decoration.slots()) {
                if (slot < 0 || slot >= inventory.getSize()) continue;
                ItemStack current = inventory.getItem(slot);
                if (current == null || current.isEmpty()) inventory.setItem(slot, item);
            }
        }
    }

    public Component title(Player viewer, String text, Placeholders values) {
        return Text.parse(papi.apply(viewer, values.applyRaw(text)), values.resolver());
    }

    private Component line(Player viewer, String text, Placeholders values) {
        return Text.item(papi.apply(viewer, values.applyRaw(text)), values.resolver());
    }

    private List<Component> lines(Player viewer, List<String> template, Placeholders values) {
        List<Component> result = new ArrayList<>();
        for (String line : values.expand(template)) result.add(line(viewer, line, values));
        return result;
    }
}

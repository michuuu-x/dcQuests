package pl.dcplugins.service;

import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import pl.dcplugins.config.ConfigManager;
import pl.dcplugins.util.PluginLogger;

import java.util.Locale;

/** Dźwięki z sekcji {@code sounds} w config.yml. */
public final class SoundService {

    private final ConfigManager config;
    private final PluginLogger logger;

    public SoundService(ConfigManager config, PluginLogger logger) {
        this.config = config;
        this.logger = logger;
    }

    public void play(Player player, String key) {
        ConfigurationSection section = config.sound(key);
        if (section == null) return;
        String name = section.getString("sound", "");
        if (name.isBlank()) return;
        try {
            player.playSound(Sound.sound(Key.key(name.toLowerCase(Locale.ROOT)), Sound.Source.MASTER,
                    (float) section.getDouble("volume", 1.0), (float) section.getDouble("pitch", 1.0)), Sound.Emitter.self());
        } catch (InvalidKeyException e) {
            logger.warn("config.yml sounds." + key + ": nieprawidłowy dźwięk " + name);
        }
    }
}

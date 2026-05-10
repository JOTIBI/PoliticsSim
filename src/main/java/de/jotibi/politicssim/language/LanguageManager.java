package de.jotibi.politicssim.language;

import de.jotibi.politicssim.PoliticsSimPlugin;
import de.jotibi.politicssim.config.ConfigKeys;
import de.jotibi.politicssim.config.ConfigManager;
import java.io.File;
import java.util.Collections;
import java.util.Map;
import org.bukkit.configuration.file.YamlConfiguration;

public final class LanguageManager {
    private final PoliticsSimPlugin plugin;
    private final ConfigManager configManager;
    private YamlConfiguration languageConfig;
    private String activeLanguage;

    public LanguageManager(PoliticsSimPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    public void load() {
        plugin.saveResource("lang/en.yml", false);
        plugin.saveResource("lang/de.yml", false);
        reload();
    }

    public void reload() {
        this.activeLanguage = configManager.config().getString(ConfigKeys.SERVER_LANGUAGE, "en").toLowerCase();
        File file = new File(plugin.getDataFolder(), "lang/" + activeLanguage + ".yml");
        if (!file.exists()) {
            activeLanguage = "en";
            file = new File(plugin.getDataFolder(), "lang/en.yml");
        }
        this.languageConfig = YamlConfiguration.loadConfiguration(file);
    }

    public String message(String key) {
        return languageConfig.getString(key, key);
    }

    public String message(String key, Map<String, String> placeholders) {
        String text = message(key);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            text = text.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return text;
    }

    public String message(String key, String placeholder, String value) {
        return message(key, Collections.singletonMap(placeholder, value));
    }

    public String activeLanguage() {
        return activeLanguage;
    }
}

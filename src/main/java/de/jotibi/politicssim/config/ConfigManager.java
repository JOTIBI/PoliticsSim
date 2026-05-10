package de.jotibi.politicssim.config;

import de.jotibi.politicssim.PoliticsSimPlugin;
import org.bukkit.configuration.file.FileConfiguration;

public final class ConfigManager {
    private final PoliticsSimPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(PoliticsSimPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public FileConfiguration config() {
        return config;
    }
}

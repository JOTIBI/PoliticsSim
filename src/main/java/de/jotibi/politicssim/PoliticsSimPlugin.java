package de.jotibi.politicssim;

import de.jotibi.politicssim.bootstrap.PluginBootstrap;
import org.bukkit.plugin.java.JavaPlugin;

public final class PoliticsSimPlugin extends JavaPlugin {

    private PluginBootstrap bootstrap;

    @Override
    public void onEnable() {
        this.bootstrap = new PluginBootstrap(this);
        this.bootstrap.enable();
    }

    @Override
    public void onDisable() {
        if (this.bootstrap != null) {
            this.bootstrap.disable();
        }
    }
}

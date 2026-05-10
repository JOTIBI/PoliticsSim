package de.jotibi.politicssim.web.controllers;

import de.jotibi.politicssim.PoliticsSimPlugin;
import de.jotibi.politicssim.web.ApiResponse;
import io.javalin.http.Context;
import java.util.HashMap;
import java.util.Map;

public final class VersionController {
    private final PoliticsSimPlugin plugin;

    public VersionController(PoliticsSimPlugin plugin) {
        this.plugin = plugin;
    }

    public void getVersion(Context context) {
        Map<String, Object> data = new HashMap<>();
        data.put("pluginVersion", plugin.getPluginMeta().getVersion());
        data.put("minecraftVersion", plugin.getServer().getBukkitVersion());
        data.put("apiVersion", "v1");
        context.json(ApiResponse.ok(true, data));
    }
}
